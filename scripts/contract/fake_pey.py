import json, os, time, itertools
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
n = itertools.count(1)
D = os.path.dirname(os.path.abspath(__file__))
class H(BaseHTTPRequestHandler):
    protocol_version = 'HTTP/1.1'
    def log_message(self, *a): pass
    def body(self):
        if self.headers.get('Transfer-Encoding') == 'chunked':
            data = b''
            while True:
                size = int(self.rfile.readline().strip(), 16)
                data += self.rfile.read(size); self.rfile.readline()
                if not size: return data
        return self.rfile.read(int(self.headers.get('Content-Length', 0)))
    def send(self, code, obj):
        out = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header('Content-Type', 'application/json'); self.send_header('Content-Length', str(len(out)))
        self.end_headers(); self.wfile.write(out)
    def do_POST(self):
        self.body()
        mode = open(D + '/mode').read().strip() if os.path.exists(D + '/mode') else ''
        if mode == 'fail': return self.send(500, {})
        if mode == 'slow': time.sleep(8)
        i = next(n)
        self.send(200, {'id': f'IDC{i}', 'qrString': f'qr-{i}'})
    def do_GET(self):
        txn = self.path.rsplit('/', 1)[1]; amount = float(txn.rsplit('_', 1)[1])
        self.send(200, {'id': txn, 'status': 'PAID', 'amount': amount, 'amountBreakdown': {'base': amount}})
ThreadingHTTPServer(('127.0.0.1', 18099), H).serve_forever()
