# Pey API

API REST de pagos: usuarios, wallets, depósitos/retiros y transferencias entre wallets.

**Stack:** Java 21 · Spring Boot 4 · Spring Security · JPA/Hibernate · MySQL 8.4 · Docker

---

## Requisitos

- [Docker](https://docs.docker.com/get-docker/) y Docker Compose
- Java 21 (solo si vas a correr la API fuera de Docker)

---

## Configuración

1. Copia la plantilla de variables de entorno:

   ```bash
   cp .env.example .env
   ```

2. Llena los valores vacíos en `.env`:

   ```bash
   # Genera un secreto para JWT (mínimo 32 caracteres)
   openssl rand -base64 48
   ```

   | Variable | Descripción | Ejemplo |
   |---|---|---|
   | `PORT` | Puerto de la API | `8080` |
   | `TZ` | Zona horaria de las fechas y de "ventas de hoy". La API la usa también en su conexión a MySQL, así que no depende de la zona del servidor de base de datos | `America/Mexico_City` |
   | `DB_HOST` | Host de MySQL (fuera de Docker) | `localhost` |
   | `DB_PORT` | Puerto de MySQL expuesto en tu máquina | `3307` |
   | `DB_NAME` | Nombre de la base de datos | `pey_db` |
   | `DB_USER` | Usuario de MySQL (no puede ser `root`) | `pey` |
   | `DB_PASSWORD` | Contraseña del usuario | — |
   | `MYSQL_ROOT_PASSWORD` | Contraseña de root del contenedor MySQL | — |
   | `CORS_ORIGINS` | Orígenes del frontend permitidos, separados por coma. No se permite `*` | `http://localhost:5173` |
   | `JWT_SECRET` | Secreto para firmar los tokens (32+ caracteres) | — |
   | `JWT_ACCESS_TTL` | Duración del access token | `15m` |
   | `JWT_REFRESH_TTL` | Duración del refresh token | `7d` |
   | `COOKIE_SECURE` | `true` en producción (requiere HTTPS) | `false` |
   | `COOKIE_SAME_SITE` | `Lax`, `Strict` o `None` (front y API en dominios distintos; requiere `COOKIE_SECURE=true`) | `Lax` |
   | `PEY_BASE_URL` | URL base de la API de Pey | `https://api.pey.mx` |
   | `PEY_API_KEY` | API key de Pey (portal.mipey.mx → Desarrollador). Sin ella, los cobros responden `502` | — |
   | `PEY_WEBHOOK_SECRET` | Secreto de los webhooks de Pey (se muestra una sola vez al crearlo) | — |
   | `SALES_EXPIRATION_MARGIN_SECONDS` | Tolerancia en segundos después de `expires_at` antes de vencer una venta o marcar un pago como tardío | `15` |
   | `SALES_EXPIRATION_POLL_INTERVAL` | Cada cuántos milisegundos se revisan las ventas por vencer | `5000` |
   | `DELIVERY_CONFIRMATION_TIMEOUT_SECONDS` | Segundos que una venta pagada espera la confirmación de entrega antes de cerrarse como `DELIVERY_FAILED` | `300` |
   | `GROQ_API_KEY` | API key de Groq para las recomendaciones (console.groq.com/keys). Vacía: se recomienda solo por ventas | — |
   | `GROQ_MODEL` | Modelo de Groq para las recomendaciones. Consulta los disponibles con `GET https://api.groq.com/openai/v1/models` | `openai/gpt-oss-20b` |
   | `GROQ_REASONING_EFFORT` | Cuánto "piensa" el modelo antes de responder (`low`, `medium`, `high`; en Qwen también `none`). Vacío: no se envía | `low` |
   | `SMTP_HOST` · `SMTP_PORT` | Servidor de correo para los avisos (STARTTLS). Vacío: no se envía correo | — · `587` |
   | `SMTP_USERNAME` · `SMTP_PASSWORD` · `SMTP_FROM` | Cuenta que envía (en Gmail, una contraseña de aplicación). `SMTP_FROM` usa el usuario si se deja vacío | — |
   | `DB_SSL_MODE` | `REQUIRED` para una base administrada (Aiven, etc.) | `PREFERRED` |
   | `TELEGRAM_BOT_TOKEN` | Token del bot de Telegram para los avisos (se crea con @BotFather). Vacío: los avisos solo se escriben en el log | — |
   | `NOTIFICATIONS_POLL_MS` | Cada cuántos milisegundos se revisan inventario y devoluciones para avisar | `15000` |

> `.env` está en `.gitignore`. Nunca lo subas al repositorio; sube solo `.env.example`.

---

## Ejecutar con Docker (recomendado)

```bash
docker compose up -d --build
```

Levanta dos contenedores:

| Contenedor | Puerto en tu máquina |
|---|---|
| `pey_api` | `http://localhost:8080` |
| `pey_mysql` | `localhost:3307` |

Las tablas se crean automáticamente al arrancar.

Comandos útiles:

```bash
docker compose logs -f api     # ver logs de la API
docker compose restart api     # reiniciar la API
docker compose up -d --build   # reconstruir tras cambios en el código
docker compose down            # detener (los datos se conservan)
docker compose down -v         # detener y BORRAR la base de datos
```

### Base de datos

El esquema vive en `01_schema.sql`, que es la fuente de verdad. MySQL lo ejecuta solo la **primera vez** que se crea el volumen, y Hibernate solo lo **valida** (`ddl-auto=validate`), no lo modifica.

Si cambias `01_schema.sql`, tienes que recrear la base: `docker compose down -v && docker compose up -d --build` (borra los datos).

Para actualizar una base **ya creada sin borrar datos**, aplica los scripts de `migrations/` una sola vez, antes de arrancar la nueva versión:

```bash
docker exec -i pey_mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE"' < migrations/002_contrato_dispositivo.sql
```

Al borrar una cuenta (`DELETE /api/peoples/me`) se eliminan en cascada sus wallets, máquinas, carriles y productos. Si la cuenta tiene **ventas** o **pagos entre wallets**, la API responde `409` y no borra nada: el historial de dinero nunca se borra. Para dar de baja máquinas, productos o carriles se usa `is_active` / `is_enabled`.

Reglas que valida la base de datos:

- Una sola venta activa (`CREATED`, `QR_SHOWN` o `PAID`) por carril.
- El producto de un carril es del mismo dueño que la máquina, y producto y precio van juntos (triggers).
- Un producto asignado a un carril no se puede borrar.
- `v_lane_stock` muestra `stock` (físico, solo baja con `DELIVERED`), `reserved` (venta activa: `CREATED`, `QR_SHOWN` o `PAID`) y `available` (lo que se puede vender).


---

## Desplegar (Render + MySQL administrado)

`render.yaml` describe el servicio web. MySQL va aparte (por ejemplo Aiven), porque Render no lo ofrece.

1. Crea la base MySQL 8.4 y carga el esquema una sola vez, con las credenciales que te dé el proveedor:

   ```bash
   DB_HOST=... DB_PORT=... DB_NAME=... DB_USER=... DB_PASSWORD=... ./scripts/deploy/load-schema.sh
   ```

2. En Render, **New → Blueprint** con este repositorio, y completa las variables que pide (nunca van en el repo). `JWT_SECRET` se genera solo.
3. En el portal de Pey, registra el webhook `https://<tu-servicio>.onrender.com/api/webhooks/pey` y pon su secreto en `PEY_WEBHOOK_SECRET`.
4. `CORS_ORIGINS` es el dominio exacto del panel web.

En el plan gratuito de Render el servicio se duerme sin tráfico: mientras duerme no corren los vencimientos ni los avisos, y el primer webhook o llamada de la máquina tarda. Para las pruebas con cobros reales conviene un plan que no duerma, o mantenerlo despierto.

---

## Ejecutar en local (desarrollo)

Útil para depurar desde el IDE. Usa el MySQL del contenedor:

```bash
docker compose up -d mysql     # solo la base de datos
./mvnw spring-boot:run         # la API, desde la raíz del proyecto
```

La API lee el `.env` automáticamente. Si la corres desde IntelliJ, verifica que el *Working directory* sea la raíz del proyecto y que la clase principal sea `com.pey.api.Main`.

---

## CI

GitHub Actions ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) se ejecuta en cada push y pull request con tres jobs en orden:

| Job | Qué hace | Comando local equivalente |
|---|---|---|
| **Lint** | Verifica las reglas de arquitectura | `python3 .agents/skills/spring-hexagonal-features/scripts/check_architecture.py src/main/java` |
| **Build** | Compila y genera el `.jar` | `./mvnw -B package -DskipTests` |
| **Test** | Ejecuta los tests | `./mvnw -B test` |

Si un job falla, los siguientes no se ejecutan.

---

## Autenticación

La sesión se maneja con **cookies HttpOnly** (el frontend nunca ve los tokens) y las contraseñas se guardan con **Argon2id** (parámetros mínimos de OWASP: 19 MB de memoria, 2 iteraciones, 1 hilo).

| Cookie | Duración | Se envía a |
|---|---|---|
| `access_token` | 15 min | Todas las rutas |
| `refresh_token` | 7 días | Solo `/api/auth` |

Flujo:

1. `POST /api/auth/register` o `POST /api/auth/login` → la API responde con las dos cookies.
2. Las demás peticiones envían la cookie automáticamente.
3. Cuando una petición responde `401`, llama a `POST /api/auth/refresh` y reintenta.
4. `POST /api/auth/logout` borra las cookies.

**En el frontend** todas las peticiones deben incluir credenciales:

```js
// fetch
fetch("http://localhost:8080/api/auth/me", { credentials: "include" });

// axios
axios.defaults.withCredentials = true;
```

---

## Endpoints

Todas las rutas requieren sesión excepto las marcadas como públicas.

### Auth — `/api/auth`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/register` | Crea usuario e inicia sesión **(pública)** |
| `POST` | `/login` | Inicia sesión **(pública)** |
| `POST` | `/refresh` | Renueva las cookies **(pública)** |
| `POST` | `/logout` | Cierra sesión **(pública)** |
| `GET` | `/me` | Usuario de la sesión actual |

```json
// POST /api/auth/register
{ "name": "Ana", "secondName": null, "lastName": "López", "secondLastName": null, "email": "ana@correo.com", "password": "minimo8caracteres" }

// POST /api/auth/login
{ "email": "ana@correo.com", "password": "minimo8caracteres" }
```

### Permisos

Cada usuario solo puede operar sobre lo suyo. El usuario se toma siempre de la sesión (cookie), nunca del body ni de la URL.

- **Wallets y transacciones:** solo las de tus propias wallets.
- **Pagos:** solo puedes pagar **desde** una wallet tuya, pero puedes pagar **a** la wallet de cualquier usuario.
- **Ver un pago:** si lo enviaste o lo recibiste.
- **Reembolsar un pago:** solo quien lo **recibió**, porque es quien devuelve el dinero.
- Si un recurso no es tuyo, la API responde `404`, igual que si no existiera, para no revelar que existe.

### Usuarios — `/api/users`

| Método | Ruta | Descripción |
|---|---|---|
| `PUT` | `/me` | Actualiza tu email |

```json
// PUT /api/users/me
{ "email": "ana@correo.com" }
```

### Personas — `/api/peoples`

El nombre y los apellidos viven en `peoples`; el email y la contraseña en `users`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/me` | Tus datos personales |
| `PUT` | `/me` | Actualiza tu nombre y apellidos |
| `DELETE` | `/me` | Elimina tu cuenta (usuario y persona) |

```json
// PUT /api/peoples/me
{ "name": "Ana", "secondName": null, "lastName": "López", "secondLastName": null }
```

Tu usuario completo (email + nombre) se consulta con `GET /api/auth/me`.

### Máquinas — `/api/machines`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/` | Registra una máquina y devuelve su `apiKey` **una sola vez** |
| `GET` | `/` | Tus máquinas, con `online` (latido en los últimos 30 s), `firmwareVersion` y `lastSeenAt` |
| `GET` | `/{id}` | Una máquina |
| `PUT` | `/{id}` | Cambia nombre, ubicación y coordenadas |
| `POST` | `/{id}/activate` · `/{id}/deactivate` | Activa o desactiva (desactivada, su clave deja de funcionar) |
| `POST` | `/{id}/rotate-key` | Genera una clave nueva; la anterior deja de servir |
| `GET` | `/{id}/events` | Últimos 50 eventos del dispositivo |

```json
// POST /api/machines
{ "name": "Expendedora 1", "locationName": "Cafetería" }
```

```json
// PUT /api/machines/{id}
{ "name": "Expendedora 1", "locationName": "Cafetería", "latitude": 19.432608, "longitude": -99.133209 }
```

`latitude` y `longitude` son opcionales y van juntas (con una sola, o fuera de rango, responde `400`). Se redondean a 6 decimales y, si no se envían, se conservan las guardadas. `GET /api/machines` y `GET /api/dashboard/machines` las devuelven (`null` si la máquina no está ubicada); el panel incluye además `online`.

En la base solo se guarda el SHA-256 de la clave.

Si tu base ya existe, agrega las columnas sin borrar el volumen:

```sql
ALTER TABLE machines
  ADD COLUMN latitude  DECIMAL(9,6) NULL AFTER location_name,
  ADD COLUMN longitude DECIMAL(9,6) NULL AFTER latitude,
  ADD CONSTRAINT ck_machines_location CHECK (
    (latitude IS NULL AND longitude IS NULL)
    OR (latitude IS NOT NULL AND longitude IS NOT NULL
        AND latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180)
  );
```

### Productos — `/api/products`

Catálogo del dueño: qué es el producto (sin precio ni existencias; eso vive en el carril).

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/` | Crea un producto (nombre único por dueño) |
| `GET` | `/` | Tus productos, por nombre |
| `GET` | `/{id}` | Un producto |
| `PUT` | `/{id}` | Edita nombre, descripción e imagen |
| `POST` | `/{id}/activate` · `/{id}/deactivate` | Activa o desactiva |
| `DELETE` | `/{id}` | Borra; si está en un carril o tiene ventas responde `409` (desactívalo) |

```json
// POST /api/products
{ "name": "Gomitas", "description": "Bolsa 50 g", "imageUrl": "https://.../gomitas.png" }
```

### Carriles — `/api/machines/{machineId}/lanes`

Un carril es un botón + un servo. Aquí vive el precio. Número de carril del 1 al 12, único por máquina.

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/` | Crea un carril vacío: `{ "laneNumber": 1, "capacity": 10, "lowStockThreshold": 2 }` (capacidad y umbral opcionales) |
| `GET` | `/` | Carriles de la máquina con su producto y precio |
| `PUT` | `/{laneId}` | Cambia capacidad y umbral (el umbral debe ser menor que la capacidad) |
| `PUT` | `/{laneId}/product` | Asigna producto y precio: `{ "productId": 1, "price": 15.50 }` (producto propio y activo) |
| `DELETE` | `/{laneId}/product` | Vacía el carril (sin producto ni precio) |
| `POST` | `/{laneId}/enable` · `/{laneId}/disable` | Habilita o deshabilita |
| `DELETE` | `/{laneId}` | Borra; si tiene ventas responde `409` (deshabilítalo) |

### Inventario — `/api/machines/{machineId}`

Las existencias no se guardan: se calculan sumando los movimientos de cada carril (vista `v_lane_stock`). `stock` es lo físico, `reserved` lo apartado por ventas en curso y `available` lo que se puede vender. `status` es `OK`, `LOW` (en o bajo el umbral) o `EMPTY`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/stock` | Existencias de todos los carriles de la máquina |
| `POST` | `/lanes/{laneId}/movements` | Registra un movimiento y devuelve las existencias del carril (`201`) |
| `GET` | `/lanes/{laneId}/movements` | Últimos 50 movimientos del carril, del más reciente al más antiguo |

```json
{ "type": "RESTOCK", "quantity": 8, "reason": "Carga del lunes" }
```

- `RESTOCK`: recarga, cantidad positiva. El carril debe tener producto.
- `WASTE`: merma (caducado, dañado), cantidad positiva que se resta.
- `ADJUSTMENT`: ajuste por conteo, cantidad con signo (`-2`, `3`), distinta de 0.

Si el resultado queda bajo 0 o supera la capacidad del carril responde `400` con el motivo. Las ventas entregadas se descuentan solas en la vista; no se registran como movimiento.

### Dispositivo (ESP32) — `/api/maquinas/{id}`

Es el contrato del firmware ([`esp32_pey/docs/API.md`](https://github.com/PeyBuilders/esp32_pey/blob/main/docs/API.md)). `{id}` es el `id` numérico de la máquina y la clave es su `apiKey`, en el header `X-Maquina-Clave`. No usa cookies.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/config` | Carriles habilitados con producto activo |
| `POST` | `/ventas` | Inicia una venta y genera el QR CoDi |
| `GET` | `/ventas/{ventaId}` | Estado: `pendiente`, `pagada`, `vencida` o `cancelada` |
| `POST` | `/ventas/{ventaId}/entrega` | Reporta `entregado` o `fallo` |
| `POST` | `/ventas/{ventaId}/cancelar` | Cancela una venta sin pagar |

```bash
BASE=http://localhost:8080/api/maquinas/7
KEY="X-Maquina-Clave: <apiKey>"

curl -H "$KEY" $BASE/config
# {"carriles":[{"carril":1,"nombre":"Agua","precio":15.50,"existencias":5}]}

curl -H "$KEY" -H "Content-Type: application/json" -d '{"carril":1}' $BASE/ventas
# {"ventaId":"42","qr":"...","monto":15.50,"expiraEnSeg":360}

curl -H "$KEY" $BASE/ventas/42
# {"estado":"pagada"}

curl -H "$KEY" -H "Content-Type: application/json" -d '{"resultado":"entregado"}' $BASE/ventas/42/entrega
# {"ok":true}

curl -X POST -H "$KEY" $BASE/ventas/43/cancelar
# {"ok":true}
```

Los errores de estas rutas llevan un código para el firmware en `error`:

```json
{ "status": 409, "error": "sin_existencias", "message": "El carril no tiene producto disponible", "timestamp": "2026-12-14T18:00:00Z" }
```

| HTTP | `error` | Cuándo |
|---|---|---|
| `400` | `carril_invalido` · `resultado_invalido` · `cuerpo_invalido` | Datos mal formados o carril inexistente |
| `401` | `clave_invalida` | Falta la clave, es incorrecta o la máquina está desactivada |
| `404` | `maquina_no_encontrada` · `venta_no_encontrada` | No existe o es de otra máquina |
| `409` | `sin_existencias` · `venta_activa` | No se puede iniciar la venta |
| `409` | `ya_pagada` | Se intentó cancelar una venta pagada |
| `409` | `no_pagada` · `entrega_distinta` | Entrega sin pago, o con un resultado distinto al ya reportado |
| `502` | `pago_no_disponible` | Pey falló o tardó más de 3 s; no queda venta abierta |

Comportamiento a tener en cuenta:

- La máquina tiene una sola venta activa. Si se repite `POST /ventas` del mismo carril mientras el QR sigue vigente, se devuelve **la misma venta y el mismo QR**.
- `entrega` y `cancelar` se pueden reintentar sin efectos dobles. El stock solo baja con `entregado`.
- Cancelar no anula el QR en CoDi (Pey no lo permite). Si alguien lo paga después, la venta queda en `PAID_AFTER_EXPIRY` como devolución pendiente y no se suelta producto.
- Una venta pagada sin reporte de entrega se cierra como `DELIVERY_FAILED` a los `DELIVERY_CONFIRMATION_TIMEOUT_SECONDS`. Si el reporte llega después, la corrige.
- `urlPuntos` todavía no se envía.
- La máquina aparece `online` si llamó a alguna de estas rutas en los últimos 30 s.

#### Rutas anteriores — `/api/device`

Siguen disponibles, con `X-Maquina-Clave` o `X-Machine-Key`. El firmware nuevo no las necesita salvo para eventos.

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/heartbeat` | Latido; body opcional `{ "firmwareVersion": "1.0.0" }` → `204` |
| `POST` | `/events` | `{ "type": "SERVO_ERROR", "message": "..." }` → `201`. Tipos: `BOOT`, `ONLINE`, `OFFLINE`, `WIFI_RECONNECT`, `SERVO_ERROR`, `SENSOR_ERROR`, `OTHER` |
| `POST` | `/sales` | `{ "laneNumber": 1 }` → `201` |
| `GET` | `/sales/active` | Venta pagada pendiente de entrega, o `{ "sale": null }` |
| `POST` | `/sales/confirm-delivery` | `{ "saleId": 123, "delivered": true }` → `200` |
| `POST` | `/recommendations` | Recomienda un producto disponible según la hora, lo más vendido y una pregunta opcional → `200` |

#### Pruebas del contrato

`./mvnw test` valida rutas, header, campos y códigos sin base de datos. Para probar todo contra MySQL (contenedor `pey_mysql` levantado) con un Pey simulado, sin cobros reales:

```bash
./scripts/contract/run.sh
```

Crea la base temporal `pey_contract_test`, arranca la API en el puerto `18098` y la borra al terminar.

### Recomendaciones con IA

El ESP32 pide una sugerencia en `POST /api/device/recommendations` para mostrarla al cliente, y el dueño puede pedirla desde el panel en `POST /api/machines/{machineId}/recommendations` (con su sesión; una máquina ajena responde `404`). La IA (Groq) se llama **solo desde el backend**; la máquina nunca habla con el modelo ni conoce su clave.

```json
// POST /api/device/recommendations (header X-Machine-Key). Body opcional
{ "question": "algo dulce" }

// 200
{ "laneNumber": 2, "productName": "Galletas", "price": 18.00, "message": "Prueba unas galletas para tu antojo dulce", "source": "AI" }
```

- Solo se recomiendan carriles habilitados, con producto activo y existencias disponibles. Si no hay ninguno responde `409`.
- El modelo recibe la hora, las ventas de los últimos 30 días (a esa hora y en total) y la pregunta. Solo puede elegir un carril de la lista; si inventa uno, se ignora.
- Si Groq falla, tarda más de 8 s, responde en otro formato o falta `GROQ_API_KEY`, se recomienda lo más vendido (`"source": "SALES"`). La venta nunca depende de la IA.
- Las respuestas de la IA se guardan en `ai_recommendations` con `lane_id`, `product_id`, la pregunta y el mensaje.
- La pregunta admite hasta 200 caracteres; el mensaje, hasta 200.

### Cobros — `/api/charges`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/qr` | Crea un QR CoDi en Pey y devuelve `id`, `qrString` y `expiresAt` |

```json
// POST /api/charges/qr
{ "amount": 15.50, "concept": "Refresco" }
```

El QR siempre se crea con `expiration = 360` (el mínimo de Pey; con 0 nunca vence). Pey no tiene sandbox: usa montos pequeños. Si Pey falla o no hay `PEY_API_KEY`, responde `502`.

### Webhook de Pey — `/api/webhooks/pey`

Ruta pública para recibir eventos firmados de Pey. Se valida la firma Standard Webhooks sobre el body crudo con `webhook-id`, `webhook-timestamp` y `webhook-signature`. Devuelve `202` después de guardar el evento; la confirmación con `GET /transaction/{transactionId}` se procesa en segundo plano. Una firma inválida responde `401`.

Los reenvíos del mismo `webhook-id` son idempotentes. El pago se registra en `codi_payments`: un monto base distinto no modifica la venta (`AMOUNT_MISMATCH`), un pago posterior al vencimiento, de una venta cancelada, o de una venta vencida cuando la máquina ya está en otra venta cambia la venta a `PAID_AFTER_EXPIRY` (`LATE`), y los pagos posteriores a uno principal quedan como `DUPLICATE`.

### Vencimiento de ventas

Un proceso programado revisa cada 5 segundos las ventas `QR_SHOWN` y solo las marca `EXPIRED` cuando `codi_charges.expires_at` más el margen de tolerancia ya quedó atrás. La transición actualiza `closed_at` en la misma operación y libera la reserva de inventario. La máquina puede dejar de mostrar el QR antes: eso no cambia el estado de la venta, que sigue activa hasta que el QR vence en Pey.

El mismo proceso borra las ventas `CREATED` que quedaron a medias y cierra como `DELIVERY_FAILED` las `PAID` sin confirmación de entrega.

El margen es el mismo que usa el webhook para decidir si un pago llegó a tiempo (`APPLIED`) o tarde (`LATE`). Corre en su propio hilo, separado del reintento de webhooks.

### Qué ve el jurado

Un usuario con acceso de solo lectura ve ventas, existencias y detalle de la máquina a través de `/api/dashboard/**`. En el detalle **no** recibe `transactionId` ni `peyPaidAt` (llegan en `null`), no ve devoluciones y no puede modificar nada.

Al dar acceso, un correo sin cuenta responde `404`. Se acepta: solo lo puede usar un dueño con sesión, y el registro ya indica si un correo existe.

### Avisos de inventario — `/api/notifications`

El dueño recibe un aviso por Telegram y/o correo cuando un carril de sus máquinas cruza un umbral o hay una devolución por hacer. El `userId` sale siempre del token.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/notifications/settings` | Ajustes de avisos del usuario: `{ "notifyEmail", "telegramChatId" }` |
| `PUT` | `/api/notifications/settings` | Guarda `{ "notifyEmail": true, "telegramChatId": "123456789" }`. `telegramChatId` es numérico (los grupos llevan `-`); `null` o `""` lo quita |
| `POST` | `/api/notifications/test` | Manda un aviso de prueba. Responde `{ "sent", "detail" }` |

Un proceso programado revisa cada 15 segundos la vista `v_lane_stock` y las devoluciones pendientes (`v_refunds`) y avisa de:

- `LOW_STOCK` y `EMPTY`: una sola vez cada vez que el carril empeora de nivel. Si se recarga y vuelve a bajar, avisa de nuevo.
- `REFUND_PENDING`: una vez por cada pago `LATE`, `DUPLICATE` o `AMOUNT_MISMATCH` sin devolver.

Lo ya avisado se guarda en la base de datos (`alert_lane_state` y `alert_refund_notified`), así que reiniciar la API no repite avisos ni pierde los que ocurrieron mientras estuvo apagada. Si Telegram falla de forma pasajera (error del servidor, límite de uso o sin conexión) el aviso se reintenta en la siguiente revisión. Si Telegram rechaza el chat, o el usuario no configuró uno, el aviso solo queda en el log. Con `notifyEmail: true` y `SMTP_HOST` configurado, el aviso también llega al correo de la cuenta; si el servidor de correo falla y Telegram tampoco lo entrega, se reintenta.

### Wallets — `/api/wallets`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | *(base)* | Crea una wallet tuya con saldo 0 |
| `GET` | *(base)* | Lista tus wallets |
| `GET` | `/{id}` | Obtiene una de tus wallets |

```json
// POST /api/wallets
{ "currency": "MXN" }
```

### Transacciones — `/api/transactions`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | *(base)* | Depósito o retiro sobre una wallet tuya |
| `GET` | `/{id}` | Obtiene una transacción de tus wallets |
| `GET` | `/wallet/{walletId}` | Historial de una wallet tuya |

```json
// POST /api/transactions   (type: DEPOSIT | WITHDRAWAL)
{ "walletId": 1, "type": "DEPOSIT", "amount": 500.00, "description": "Recarga" }
```

### Pagos — `/api/payments`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | *(base)* | Paga desde una wallet tuya a cualquier wallet de la misma moneda |
| `GET` | `/{id}` | Obtiene un pago que enviaste o recibiste |
| `GET` | `/wallet/{walletId}` | Pagos enviados y recibidos por una wallet tuya |
| `POST` | `/{id}/refund` | Reembolsa un pago que recibiste (solo una vez) |

```json
// POST /api/payments
{ "fromWalletId": 1, "toWalletId": 2, "amount": 120.50, "concept": "Cena" }
```

### Formato de errores

Todas las respuestas de error tienen la misma forma:

```json
{
  "status": 400,
  "message": "Datos inválidos",
  "errors": { "email": "El email no es válido" },
  "timestamp": "2026-12-05T05:42:01.887Z"
}
```

| Status | Cuándo |
|---|---|
| `400` | Validación fallida o regla de negocio (ej. saldo insuficiente) |
| `401` | Sin sesión, sesión expirada o credenciales incorrectas |
| `404` | Recurso no encontrado o que no te pertenece |
| `500` | Error interno (se registra en los logs) |

---

## Arquitectura

Arquitectura hexagonal organizada por features (*Screaming Architecture*): al abrir `features/` se ve de qué trata el negocio.

```
src/main/java/com/pey/api/
├── Main.java
├── core/                         Lo compartido por todas las features
│   ├── config/                   CORS
│   ├── exception/                Excepciones y manejador global de errores
│   ├── security/                 Spring Security, JWT, Argon2 (+ puertos PasswordHasher, TokenIssuer, TokenVerifier)
│   ├── transaction/              Puerto TransactionRunner y su implementación con Spring
│   └── web/                      RequestReader (lee y valida requests)
└── features/
    ├── auth/
    ├── charges/
    ├── inventory/
    ├── lanes/
    ├── machines/
    ├── notifications/
    ├── peoples/
    ├── products/
    ├── refunds/
    ├── sales/
    ├── users/
    ├── recommendations/
    ├── webhooks/
    ├── wallets/
    ├── transactions/
    └── payments/
        ├── domain/
        │   ├── entities/         Modelo y reglas de negocio (sin Spring)
        │   ├── exceptions/       Excepciones del dominio (ej. InsufficientFundsException)
        │   └── repositories/     Interfaces (puertos)
        ├── application/
        │   ├── dto/
        │   │   ├── request/      Entrada nombrada por acción: CreatePaymentRequest, UpdateUserRequest...
        │   │   └── response/     Salida: PaymentResponse, UserResponse...
        │   ├── services/         Lógica compartida por varios casos de uso (SessionIssuer, WalletTransfer)
        │   └── usecases/         Un caso de uso por clase: CreatePayment, RefundPayment...
        └── infrastructure/
            ├── adapters/         JPA + MySQL: XJpaEntity, XJpaRepository, XMapper, MySQLXRepository
            ├── controllers/      Handlers HTTP
            ├── dependencies/     Inyección de dependencias de la feature
            ├── handlers/         Traduce las excepciones del dominio a respuestas HTTP
            └── routes/           Registro de rutas: .GET(), .POST(), .PUT()...
```

Las dependencias apuntan siempre hacia adentro: `infrastructure → application → domain`.

- `domain` no importa nada de Spring, JPA ni de `core`.
- `application` no importa Spring ni `infrastructure`; usa puertos (`PasswordHasher`, `TokenIssuer`, `TokenVerifier`, `TransactionRunner`, repositorios).
- Entre features solo se depende del `domain` de la otra feature (sus entidades e interfaces).
- `core` no depende de ninguna feature.

### Agregar una feature nueva

Toma `users` como plantilla y sigue este orden:

1. `domain/entities/` — la entidad.
2. `domain/repositories/` — la interfaz del repositorio.
3. `application/dto/request/` — un request por acción (`CreateXRequest`, `UpdateXRequest`) con sus validaciones; `application/dto/response/` — `XResponse`.
4. `application/usecases/` — un caso de uso por acción, con método `execute()`.
5. `infrastructure/adapters/` — `XJpaEntity`, `XJpaRepository`, `XMapper` (dominio ↔ JPA) y `MySQLXRepository`.
6. `infrastructure/controllers/` — los handlers (`ServerRequest` → `ServerResponse`).
7. `infrastructure/dependencies/` — construye repositorio, casos de uso y controller con `@Bean`.
8. `infrastructure/routes/` — registra las rutas.

Si la feature tiene rutas públicas (sin sesión), declara un bean `PublicRoutes` en su `routes/`. No hace falta tocar `core`:

```java
@Bean
public PublicRoutes authPublicRoutes() {
    return PublicRoutes.of("/api/auth/login", "/api/auth/register");
}
```

### Reglas de arquitectura

Todas las reglas del proyecto están en la skill [`.agents/skills/spring-hexagonal-features/`](.agents/skills/spring-hexagonal-features/SKILL.md), con plantillas de código en `references/`. Funciona con varios agentes:

| Agente | Cómo la encuentra |
|---|---|
| Codex | `.agents/skills/` + `AGENTS.md` |
| OpenCode | `.agents/skills/` + `AGENTS.md` |
| Claude Code | `.claude/skills/` (enlace simbólico a `.agents/skills/`) + `CLAUDE.md` (importa `AGENTS.md`) |
| Cursor, Copilot y otros | `AGENTS.md` (resumen de reglas con referencia a la skill) |

Para verificar que el código cumple la arquitectura (regla de dependencia, una clase por archivo, sin comentarios, DTOs, etc.):

```bash
python3 .agents/skills/spring-hexagonal-features/scripts/check_architecture.py src/main/java
```
