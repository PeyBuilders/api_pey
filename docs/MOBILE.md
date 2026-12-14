# Requerimientos de la app móvil

Qué necesita la app móvil para trabajar con el backend de la máquina expendedora con CoDi.

La app es el **panel del dueño** y la **vista de solo lectura del jurado**. No cobra, no habla con Pey y no habla con la máquina: todo pasa por esta API.

```
App móvil  ──HTTPS──►  API (este repo)  ──►  Pey (CoDi)
                            ▲
                            └── Máquina (ESP32)
```

Estado de cada endpoint:

- ✅ **Disponible:** ya existe y está probado.
- 🕓 **Planeado:** ruta propuesta según el issue indicado. El contrato JSON final se publica al cerrar el issue.

---

## 1. Pantallas y funciones

### Prioridad alta (núcleo)

| Pantalla | Qué hace | Endpoints |
|---|---|---|
| Registro | Nombre, segundo nombre (opcional), apellido, segundo apellido (opcional), email y contraseña | ✅ `POST /api/auth/register` |
| Inicio de sesión | Email y contraseña | ✅ `POST /api/auth/login` |
| Perfil | Ver y editar nombre y apellidos; cambiar email; eliminar cuenta | ✅ `GET /api/auth/me`, `PUT /api/peoples/me`, `PUT /api/users/me`, `DELETE /api/peoples/me` |
| Ventas de hoy | Total de intentos, ventas pagadas, ingresos, entregadas, fallidas y vencidas por máquina | ✅ `GET /api/dashboard/machines/{machineId}/daily-sales` |
| Detalle de ventas | Lista con carril, producto, monto, estado y horas (pagada y entregada) | ✅ `GET /api/dashboard/machines/{machineId}/sales` |
| Existencias por carril | Stock, reservado, disponible y estado (`OK`, `LOW`, `EMPTY`) | ✅ `GET /api/machines/{machineId}/stock` |

### Prioridad media (Propuesta B: inventario inteligente)

| Pantalla | Qué hace | Endpoints |
|---|---|---|
| Máquinas | Alta de máquina (muestra el token del ESP32 **una sola vez**), lista, estado en línea, editar, activar o desactivar, rotar clave y ver eventos | ✅ `/api/machines` (ver README) |
| Productos | Catálogo del dueño: crear, editar, activar o desactivar y borrar (si no está en uso) | ✅ `/api/products` (ver README) |
| Carriles | Crear, asignar o vaciar producto y precio, capacidad, umbral de aviso, habilitar o deshabilitar y borrar | ✅ `/api/machines/{machineId}/lanes` (ver README) |
| Recargas | Registrar recarga, ajuste o merma por carril y ver su historial | ✅ `/api/machines/{machineId}/lanes/{laneId}/movements` (ver README) |
| Devoluciones | Pagos por devolver (`PENDING`), a revisar (`REVIEW`) y hechos (`DONE`); registrar devolución con su clave SPEI | ✅ `/api/refunds` |
| Notificaciones | Activar avisos por Telegram o correo | ✅ `/api/notifications` |

### Opcional

| Pantalla | Qué hace | Endpoints |
|---|---|---|
| Recomendaciones con IA | Sugerencias por hora o por lo más vendido | ✅ `POST /api/machines/{machineId}/recommendations` (solo dueño; body opcional `{ "question" }`) |

### Modo jurado (solo lectura)

Un usuario con acceso de solo lectura a una máquina (`machine_viewers`) ve ventas, existencias y detalle, sin botones de edición. Usa las rutas de `/api/dashboard`; las demás rutas de la máquina responden `404`. `GET /api/dashboard/machines` indica con `role` (`OWNER` o `VIEWER`) qué puede hacer en cada una.

---

## 2. Autenticación (importante)

La API **no devuelve tokens en el body**. La sesión viaja en dos cookies `HttpOnly`:

| Cookie | Ruta | Duración | Uso |
|---|---|---|---|
| `access_token` | `/` | 15 min | Se envía en todas las peticiones |
| `refresh_token` | `/api/auth` | 7 días | Solo para renovar la sesión |

En una app nativa no hay navegador que guarde las cookies, así que la app debe:

1. **Usar un cookie jar persistente** que guarde las cookies de `Set-Cookie` y respete su `path` y su `Max-Age`.
   - Flutter: `dio` + `dio_cookie_manager` + `PersistCookieJar` (de `cookie_jar`).
   - Android nativo: `OkHttp` + `PersistentCookieJar`.
   - iOS nativo: `HTTPCookieStorage` (por defecto en `URLSession`).
2. **Renovar automáticamente:** si una petición responde `401`, llamar `POST /api/auth/refresh` y, si responde `200`, repetir la petición original una sola vez. Si el refresh también da `401`, mandar al login.
3. **Cerrar sesión** con `POST /api/auth/logout` y limpiar el cookie jar.
4. **No guardar** contraseñas ni leer las cookies a mano.

El `userId` sale siempre de la sesión. **Nunca** se manda en el body ni en la URL; por eso las rutas del usuario terminan en `/me`.

---

## 3. Endpoints disponibles hoy ✅

Base: `https://<dominio>/api` (local: `http://<ip-de-la-pc>:8080/api`; desde el emulador de Android, `http://10.0.2.2:8080/api`).

### Autenticación — `/api/auth`

```json
// POST /api/auth/register   → 201 + cookies
{ "name": "Ana", "secondName": null, "lastName": "López", "secondLastName": null,
  "email": "ana@correo.com", "password": "minimo8caracteres" }

// POST /api/auth/login      → 200 + cookies
{ "email": "ana@correo.com", "password": "minimo8caracteres" }

// Respuesta de register, login y GET /api/auth/me
{ "id": 1, "name": "Ana", "secondName": null, "lastName": "López", "secondLastName": null,
  "email": "ana@correo.com", "createdAt": "2026-12-07T10:00:00" }
```

| Método | Ruta | Respuesta |
|---|---|---|
| `POST` | `/refresh` | `200` con cookies nuevas, o `401` |
| `POST` | `/logout` | `204` y borra las cookies |
| `GET` | `/me` | Usuario de la sesión |

### Persona — `/api/peoples`

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| `GET` | `/me` | — | `{ id, name, secondName, lastName, secondLastName, createdAt }` |
| `PUT` | `/me` | `{ name, secondName, lastName, secondLastName }` | Igual que `GET` |
| `DELETE` | `/me` | — | `204`, o `409` si la cuenta tiene ventas o pagos |

### Usuario — `/api/users`

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| `PUT` | `/me` | `{ "email": "nuevo@correo.com" }` | `{ id, email, createdAt }` |

---

### Ubicación de las máquinas

| Método | Ruta | Notas |
|---|---|---|
| `PUT` | `/api/machines/{id}` | `{ "name", "locationName", "latitude", "longitude" }`. Solo el dueño. Las coordenadas son opcionales, van juntas y se redondean a 6 decimales; si no se envían, se conservan |
| `GET` | `/api/machines` | Cada máquina trae `latitude`, `longitude` y `online` |
| `GET` | `/api/dashboard/machines` | Dueño y jurado: `{ id, name, locationName, active, role, latitude, longitude, online }` |

Sin ubicar, `latitude` y `longitude` llegan en `null`. `online` significa latido en los últimos 30 s. `name` es obligatorio en el `PUT` y `locationName` se borra si no se envía.

---

### Zona horaria

Las fechas llegan sin zona, en hora de Ciudad de México, y el "día" de los reportes de ventas es el día en esa zona.

### Panel — `/api/dashboard/machines` (dueño y jurado)

| Método | Ruta | Parámetros |
|---|---|---|
| `GET` | `` | — |
| `GET` | `/{machineId}/daily-sales` | `from`, `to` (`AAAA-MM-DD`). Por defecto los últimos 7 días; máximo 92 |
| `GET` | `/{machineId}/product-sales` | — |
| `GET` | `/{machineId}/sales` | `limit` de 1 a 200; por defecto 50 |
| `GET` | `/{machineId}/stock` | — |

Todas devuelven un arreglo. Para el jurado, `transactionId` y `peyPaidAt` del detalle llegan en `null`.

```json
// daily-sales
[{ "date": "2026-12-14", "attempts": 8, "paidCount": 5, "revenue": 77.50, "deliveredCount": 4,
   "deliveryFailedCount": 1, "expiredCount": 3, "paidAfterExpiryCount": 0, "pendingRefundCount": 1,
   "pendingRefundAmount": 15.50, "refundedCount": 0, "refundedAmount": 0.00 }]

// product-sales
[{ "productId": 1, "productName": "Agua", "unitsSold": 12, "revenue": 186.00 }]

// sales
[{ "saleId": 42, "laneNumber": 1, "productName": "Agua", "amount": 15.50, "status": "DELIVERED",
   "createdAt": "2026-12-14T10:00:00", "paidAt": "2026-12-14T10:00:20", "closedAt": "2026-12-14T10:00:26",
   "transactionId": "...", "peyPaidAt": "2026-12-14T10:00:19", "refundedAt": null,
   "pendingRefundCount": 0, "secondsPaidToDelivered": 6.0 }]

// stock
[{ "laneId": 1, "laneNumber": 1, "productId": 1, "productName": "Agua", "price": 15.50, "capacity": 10,
   "lowStockThreshold": 2, "enabled": true, "stock": 5, "reserved": 0, "available": 5, "status": "OK" }]
```

### Jurado — `/api/machines/{machineId}/viewers` (solo dueño)

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `` | `[{ "userId", "email", "createdAt" }]` |
| `POST` | `` | `{ "email" }` de una cuenta ya registrada → `201` |
| `DELETE` | `/{userId}` | Quita el acceso → `204` |

### Devoluciones — `/api/refunds`

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `?status=PENDING\|REVIEW\|DONE` | Sin `status`, todas |
| `POST` | `/{paymentId}` | `{ "reference": "<clave de rastreo SPEI>" }`. La devolución se hace fuera de la app; aquí solo se registra |

```json
[{ "paymentId": 9, "saleId": 42, "machineId": 7, "laneNumber": 1, "saleStatus": "DELIVERY_FAILED",
   "outcome": "APPLIED", "amount": 15.50, "amountTotal": 15.50, "transactionId": "...", "trackingKey": "...",
   "paidAt": "2026-12-14T10:00:19", "refundedAt": null, "refundReference": null, "status": "PENDING" }]
```

### Notificaciones — `/api/notifications`

Los avisos se envían por Telegram y, con `notifyEmail: true`, también al correo de la cuenta (requiere SMTP configurado en el servidor).

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/settings` | `{ "notifyEmail": false, "telegramChatId": "123456789" }` |
| `PUT` | `/settings` | Mismos campos; `telegramChatId` vacío lo quita |
| `POST` | `/test` | `{ "sent": true, "detail": "..." }` |

---

## 4. Errores

Todas las respuestas de error tienen la misma forma y el mensaje viene en español, listo para mostrarse:

```json
{ "status": 400, "message": "Datos inválidos",
  "errors": { "lastName": "El apellido es obligatorio" },
  "timestamp": "2026-12-07T16:00:00Z" }
```

| Código | Qué hacer en la app |
|---|---|
| `400` | Mostrar `message` y, si hay `errors`, marcar cada campo |
| `401` | Intentar refresh; si falla, ir al login |
| `404` | "No encontrado" (también si el recurso no es tuyo) |
| `409` | Mostrar `message` (ej. no se puede borrar la cuenta porque tiene ventas) |
| `502` | Problema con Pey; mostrar `message` y permitir reintentar |
| `500` | Error genérico |

---

## 5. Reglas para mostrar los datos

- **Dinero:** llega como número decimal (`15.50`). Parsearlo como decimal exacto (`Decimal` en Dart, `BigDecimal` en Kotlin), **nunca** `double` para sumar. Mostrar en MXN con dos decimales.
- **Fechas:** `createdAt` y similares llegan sin zona (`2026-12-07T10:00:00`) en la hora del servidor (Ciudad de México). Mostrarlas tal cual.
- **Estados de venta:** `CREATED`, `QR_SHOWN`, `PAID`, `DELIVERED`, `DELIVERY_FAILED`, `EXPIRED`, `PAID_AFTER_EXPIRY`, `CANCELLED`. Sugerencia de texto:

  | Estado | Texto | Color |
  |---|---|---|
  | `DELIVERED` | Entregada | Verde |
  | `PAID` | Pagada, entregando | Azul |
  | `QR_SHOWN` / `CREATED` | Esperando pago | Gris |
  | `EXPIRED` | Vencida | Gris |
  | `CANCELLED` | Cancelada | Gris |
  | `DELIVERY_FAILED` | Pagada sin entregar (revisar) | Rojo |
  | `PAID_AFTER_EXPIRY` | Pago tardío: devolución pendiente | Naranja |

- **Ingresos:** usar el `revenue` que manda la API; ya excluye pagos tardíos, duplicados, con monto distinto y devoluciones. No recalcularlo en la app.
- **Existencias:** `available` es lo que se puede vender; `stock` es lo físico. El estado `LOW` y `EMPTY` lo calcula la API.
- **Token de máquina:** al crear una máquina, el token del ESP32 se muestra **una sola vez**. La app debe dejar copiarlo y advertir que no se podrá ver de nuevo.

---

## 6. Requerimientos no funcionales

- **HTTPS** en producción (las cookies van con `Secure`).
- **Actualización:** en "Ventas de hoy" y "Existencias", refrescar al abrir la pantalla, con pull-to-refresh y cada 10–15 s mientras está visible. No hay WebSockets.
- **Sin conexión:** mostrar el último dato con un aviso de "sin conexión"; no permitir editar.
- **Idioma:** español.
- **Sin secretos en la app:** ninguna clave de Pey, del backend ni del ESP32 vive en el código de la app.

---

## 7. Lo que falta acordar con el backend

- Recomendaciones con IA (#13).
- URL pública del backend desplegado (#12).
- Usuario de prueba para el jurado.
