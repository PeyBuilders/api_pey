import base64, hashlib, hmac, json, os, subprocess, sys, time, urllib.request, urllib.error, datetime, pathlib
D = pathlib.Path(__file__).parent
API = 'http://127.0.0.1:18098'
DB = os.environ['CONTRACT_DB']
PW = os.environ['MYSQL_ROOT_PASSWORD']
SECRET = base64.b64encode(b'e2e-secret-e2e-secret-e2e').decode()
def sql(q):
    r = subprocess.run(['docker', 'exec', '-i', '-e', 'MYSQL_PWD', 'pey_mysql', 'mysql', '-uroot', '-N', DB],
                       input=q, text=True, capture_output=True, env={**os.environ, 'MYSQL_PWD': PW})
    if r.returncode: raise SystemExit(r.stderr)
    return r.stdout.strip()
def call(method, path, key='mk_e2e', body=None, header='X-Maquina-Clave', raw=None, extra=None):
    data = raw if raw is not None else (None if body is None else json.dumps(body).encode())
    req = urllib.request.Request(API + path, data=data, method=method)
    if key: req.add_header(header, key)
    if data is not None: req.add_header('Content-Type', 'application/json')
    for k, v in (extra or {}).items(): req.add_header(k, v)
    started = time.time()
    try:
        with urllib.request.urlopen(req, timeout=30) as r: code, out = r.status, r.read()
    except urllib.error.HTTPError as e: code, out = e.code, e.read()
    call.elapsed = time.time() - started
    try: return code, json.loads(out) if out else None
    except ValueError: return code, out
fails = []
def check(name, cond, got=''):
    print(('ok   ' if cond else 'FAIL ') + name + ('' if cond else f'  -> {got}'))
    if not cond: fails.append(name)
def expect(name, result, code, error=None):
    c, b = result
    check(name, c == code and (error is None or b.get('error') == error), result)
    return b
def mode(m): (D / 'mode').write_text(m)
def webhook(event, sale_id, amount, paid_at=None):
    qr = sql(f'SELECT external_id FROM codi_charges WHERE sale_id={sale_id}')
    paid = int(time.time()) if paid_at is None else paid_at
    body = json.dumps({'type': 'codi.qr.payment_received', 'data': {'transactionId': f'txn{event}_{amount}',
                       'codiQrId': qr, 'datePaid': paid, 'metadata': {'trackingKey': 'T'}}})
    ts = str(int(time.time()))
    sig = base64.b64encode(hmac.new(base64.b64decode(SECRET), f'{event}.{ts}.{body}'.encode(), hashlib.sha256).digest()).decode()
    c, b = call('POST', '/api/webhooks/pey', key=None, raw=body.encode(),
                extra={'webhook-id': event, 'webhook-timestamp': ts, 'webhook-signature': 'v1,' + sig})
    for _ in range(50):
        time.sleep(0.2)
        st = sql(f"SELECT processing_status FROM webhook_events WHERE external_event_id='{event}'")
        if st not in ('', 'RECEIVED'): break
    return c, st
def status(i): return sql(f'SELECT status FROM sales WHERE id={i}')
def stock(): return sql('SELECT stock, reserved, available FROM v_lane_stock WHERE lane_number=1').split('\t')

sql(f"""
INSERT INTO peoples (id, created_at, name, last_name) VALUES (1, NOW(6), 'E2E', 'Test');
INSERT INTO users (id, created_at, email, password_hash, people_id) VALUES (1, NOW(6), 'e2e@example.test', 'x', 1);
INSERT INTO machines (id, user_id, name, api_key_hash) VALUES (7, 1, 'M7', '{hashlib.sha256(b'mk_e2e').hexdigest()}');
INSERT INTO products (id, user_id, name, is_active) VALUES (1,1,'Agua',1),(2,1,'Papas',1),(3,1,'Baja',0);
INSERT INTO lanes (id, machine_id, lane_number, product_id, price, is_enabled) VALUES
 (1,7,1,1,15.50,1),(2,7,2,2,20.00,1),(3,7,3,3,9.00,1),(4,7,4,2,9.00,0);
INSERT INTO stock_movements (lane_id, movement_type, quantity_delta) VALUES (1,'RESTOCK',5),(3,'RESTOCK',5),(4,'RESTOCK',5);
""")
mode('')
M = '/api/maquinas/7'
b = expect('config 200', call('GET', M + '/config'), 200)
check('config solo carriles activos', [c['carril'] for c in b['carriles']] == [1, 2], b)
check('config datos', b['carriles'][0] == {'carril': 1, 'nombre': 'Agua', 'precio': 15.5, 'existencias': 5} and b['carriles'][1]['existencias'] == 0, b)
check('heartbeat registrado', sql('SELECT COUNT(*) FROM machine_status WHERE machine_id=7') == '1')
expect('sin clave 401', call('GET', M + '/config', key=None), 401, 'clave_invalida')
expect('clave mala 401', call('GET', M + '/config', key='nope'), 401, 'clave_invalida')
expect('otra maquina 404', call('GET', '/api/maquinas/8/config'), 404, 'maquina_no_encontrada')
expect('id no numerico 404', call('GET', '/api/maquinas/abc/config'), 404, 'maquina_no_encontrada')
expect('header anterior sigue sirviendo', call('GET', M + '/config', header='X-Machine-Key'), 200)
expect('carril fuera de rango', call('POST', M + '/ventas', body={'carril': 13}), 400, 'carril_invalido')
expect('carril inexistente', call('POST', M + '/ventas', body={'carril': 9}), 400, 'carril_invalido')
expect('sin cuerpo', call('POST', M + '/ventas', raw=b''), 400, 'cuerpo_invalido')
expect('json roto', call('POST', M + '/ventas', raw=b'{'), 400, 'cuerpo_invalido')
expect('sin existencias', call('POST', M + '/ventas', body={'carril': 2}), 409, 'sin_existencias')
expect('producto inactivo', call('POST', M + '/ventas', body={'carril': 3}), 409, 'sin_existencias')
expect('carril deshabilitado', call('POST', M + '/ventas', body={'carril': 4}), 409, 'sin_existencias')
mode('fail')
expect('pey falla 502', call('POST', M + '/ventas', body={'carril': 1}), 502, 'pago_no_disponible')
check('no queda venta huerfana', sql('SELECT COUNT(*) FROM sales') == '0')
mode('slow')
expect('pey lento 502', call('POST', M + '/ventas', body={'carril': 1}), 502, 'pago_no_disponible')
check('responde antes de 5 s', call.elapsed < 5, call.elapsed)
check('no queda venta tras timeout', sql('SELECT COUNT(*) FROM sales') == '0')
mode('')
v = expect('crear venta 200', call('POST', M + '/ventas', body={'carril': 1}), 200)
sid = v['ventaId']
check('forma de la venta', isinstance(sid, str) and v['qr'].startswith('qr-') and v['monto'] == 15.5 and 355 <= v['expiraEnSeg'] <= 360, v)
w = expect('reintento devuelve el mismo qr', call('POST', M + '/ventas', body={'carril': 1}), 200)
check('misma venta', w['ventaId'] == sid and w['qr'] == v['qr'], w)
expect('otro carril con venta activa', call('POST', M + '/ventas', body={'carril': 2}), 409, 'venta_activa')
check('pendiente', call('GET', f'{M}/ventas/{sid}')[1] == {'estado': 'pendiente'})
expect('venta inexistente', call('GET', M + '/ventas/999'), 404, 'venta_no_encontrada')
expect('entrega sin pagar', call('POST', f'{M}/ventas/{sid}/entrega', body={'resultado': 'entregado'}), 409, 'no_pagada')
expect('resultado invalido', call('POST', f'{M}/ventas/{sid}/entrega', body={'resultado': 'x'}), 400, 'resultado_invalido')
check('reservado', stock() == ['5', '1', '4'], stock())
check('webhook pagado', webhook('e1', sid, 15.5) == (202, 'PROCESSED'))
check('estado pagada', call('GET', f'{M}/ventas/{sid}')[1] == {'estado': 'pagada'} and status(sid) == 'PAID', status(sid))
check('stock no baja al pagar', stock() == ['5', '1', '4'], stock())
expect('cancelar pagada', call('POST', f'{M}/ventas/{sid}/cancelar'), 409, 'ya_pagada')
check('entrega ok', call('POST', f'{M}/ventas/{sid}/entrega', body={'resultado': 'entregado'}) == (200, {'ok': True}))
check('entrega repetida ok', call('POST', f'{M}/ventas/{sid}/entrega', body={'resultado': 'entregado'}) == (200, {'ok': True}))
expect('entrega contradictoria', call('POST', f'{M}/ventas/{sid}/entrega', body={'resultado': 'fallo'}), 409, 'entrega_distinta')
check('stock baja al entregar', stock() == ['4', '0', '4'], stock())

c = call('POST', M + '/ventas', body={'carril': 1})[1]['ventaId']
check('cancelar ok', call('POST', f'{M}/ventas/{c}/cancelar') == (200, {'ok': True}))
check('cancelar repetido ok', call('POST', f'{M}/ventas/{c}/cancelar') == (200, {'ok': True}))
check('estado cancelada', call('GET', f'{M}/ventas/{c}')[1] == {'estado': 'cancelada'})
check('pago tras cancelar', webhook('e2', c, 15.5) == (202, 'PROCESSED') and status(c) == 'PAID_AFTER_EXPIRY', status(c))

x = call('POST', M + '/ventas', body={'carril': 1})[1]['ventaId']
sql(f'UPDATE codi_charges SET expires_at = NOW(6) - INTERVAL 1 HOUR - INTERVAL 1 DAY WHERE sale_id={x}')
time.sleep(3)
check('vence sola', status(x) == 'EXPIRED' and call('GET', f'{M}/ventas/{x}')[1] == {'estado': 'vencida'}, status(x))
check('cancelar vencida ok', call('POST', f'{M}/ventas/{x}/cancelar') == (200, {'ok': True}) and status(x) == 'EXPIRED')

y = call('POST', M + '/ventas', body={'carril': 1})[1]['ventaId']
sql(f'UPDATE codi_charges SET expires_at = NOW(6) + INTERVAL 1 DAY WHERE sale_id={y}')
check('pago a tiempo de vencida con otra venta activa', webhook('e3', x, 15.5, 946684800) == (202, 'PROCESSED') and status(x) == 'PAID_AFTER_EXPIRY', (status(x), status(y)))

webhook('e4', y, 15.5)
time.sleep(8)
check('PAID sin confirmar se cierra', status(y) == 'DELIVERY_FAILED' and sql(f'SELECT auto_closed FROM sales WHERE id={y}') == '1', status(y))
check('reporte tardio corrige', call('POST', f'{M}/ventas/{y}/entrega', body={'resultado': 'entregado'}) == (200, {'ok': True}) and status(y) == 'DELIVERED', status(y))

sql("INSERT INTO sales (lane_id, product_id, amount, status, created_at) VALUES (2,2,20,'CREATED', NOW(6) - INTERVAL 1 DAY)")
time.sleep(3)
check('CREATED abandonada se borra', sql("SELECT COUNT(*) FROM sales WHERE status='CREATED'") == '0')

z = expect('ruta anterior /api/device/sales', call('POST', '/api/device/sales', header='X-Machine-Key', body={'laneNumber': 1}), 201)
expect('ruta anterior sin pagar 400', call('POST', '/api/device/sales/confirm-delivery', header='X-Machine-Key', body={'saleId': z['saleId'], 'delivered': True}), 400)
expect('ruta anterior activa', call('GET', '/api/device/sales/active', header='X-Machine-Key'), 200)
print('FALLOS:', fails)
sys.exit(bool(fails))
