CREATE TABLE IF NOT EXISTS peoples (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  created_at    DATETIME(6)  NOT NULL,
  name          VARCHAR(100) NOT NULL,
  second_name   VARCHAR(100) NULL,
  last_name     VARCHAR(100) NOT NULL,
  second_last_name VARCHAR(100) NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  created_at    DATETIME(6)  NOT NULL,
  email         VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  people_id     BIGINT       NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email),
  UNIQUE KEY uk_users_people (people_id),
  CONSTRAINT fk_users_peoples FOREIGN KEY (people_id) REFERENCES peoples (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- wallets.balance es un saldo guardado a propósito (es derivable de
-- transactions): se actualiza SIEMPRE en la misma transacción que el movimiento.
CREATE TABLE IF NOT EXISTS wallets (
  id         BIGINT        NOT NULL AUTO_INCREMENT,
  balance    DECIMAL(19,2) NOT NULL,
  created_at DATETIME(6)   NOT NULL,
  currency   VARCHAR(3)    NOT NULL,
  user_id    BIGINT        NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT ck_wallets_balance CHECK (balance >= 0),
  CONSTRAINT fk_wallets_users FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  amount      DECIMAL(19,2) NOT NULL,
  created_at  DATETIME(6)   NOT NULL,
  description VARCHAR(255)  NULL,
  type        ENUM('DEPOSIT','WITHDRAWAL') NOT NULL,
  wallet_id   BIGINT        NOT NULL,
  PRIMARY KEY (id),
  KEY idx_transactions_wallet (wallet_id),
  CONSTRAINT fk_transactions_wallet FOREIGN KEY (wallet_id) REFERENCES wallets (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  amount         DECIMAL(19,2) NOT NULL,
  concept        VARCHAR(255)  NULL,
  created_at     DATETIME(6)   NOT NULL,
  from_wallet_id BIGINT        NOT NULL,
  status         ENUM('COMPLETED','REFUNDED') NOT NULL,
  to_wallet_id   BIGINT        NOT NULL,
  PRIMARY KEY (id),
  KEY idx_payments_from (from_wallet_id),
  KEY idx_payments_to (to_wallet_id),
  CONSTRAINT fk_payments_from_wallet FOREIGN KEY (from_wallet_id) REFERENCES wallets (id),
  CONSTRAINT fk_payments_to_wallet   FOREIGN KEY (to_wallet_id)   REFERENCES wallets (id)
) ENGINE=InnoDB;

-- =====================================================================
-- TABLAS NUEVAS DE LA MÁQUINA EXPENDEDORA
-- =====================================================================

-- 1. user_notification_settings · feature notifications
--    Datos de contacto del usuario para avisos de inventario (Propuesta B).
--    Está separada de users para que users solo guarde credenciales
--    (email + password); además telegram_chat_id depende SOLO del usuario (2FN).
CREATE TABLE user_notification_settings (
  user_id          BIGINT      NOT NULL,
  notify_email     TINYINT(1)  NOT NULL DEFAULT 0,
  telegram_chat_id VARCHAR(40) NULL,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_uns_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 2. machines · feature machines
--    user_id = dueño (se comprueba con ensureOwnedBy, igual que wallets).
--    api_key_hash = SHA-256 del token del ESP32 (NO es credencial de Pey).
--    Solo datos fijos de la máquina; el estado del dispositivo vive en machine_status.
CREATE TABLE machines (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  user_id          BIGINT       NOT NULL,
  name             VARCHAR(100) NOT NULL,
  location_name    VARCHAR(150) NULL,
  latitude         DECIMAL(9,6) NULL,
  longitude        DECIMAL(9,6) NULL,
  api_key_hash     CHAR(64)     NOT NULL,
  is_active        TINYINT(1)   NOT NULL DEFAULT 1,
  created_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_machines_api_key  UNIQUE (api_key_hash),
  CONSTRAINT uq_machines_user_name UNIQUE (user_id, name),
  CONSTRAINT fk_machines_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT ck_machines_location CHECK (
    (latitude IS NULL AND longitude IS NULL)
    OR (latitude IS NOT NULL AND longitude IS NOT NULL
        AND latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180)
  )
) ENGINE=InnoDB;

-- 2b. machine_status · feature machines
--     Estado cambiante del dispositivo (relación 1 a 1 con machines).
CREATE TABLE machine_status (
  machine_id       BIGINT      NOT NULL,
  firmware_version VARCHAR(30) NULL,
  last_seen_at     DATETIME(6) NULL COMMENT 'Último latido; en línea = menos de ~30 s',
  PRIMARY KEY (machine_id),
  CONSTRAINT fk_ms_machine FOREIGN KEY (machine_id) REFERENCES machines (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. machine_viewers · feature machines
--    Usuarios con acceso de SOLO LECTURA a una máquina (el jurado).
--    Relación muchos a muchos pura, sin atributos que dependan de una sola parte.
CREATE TABLE machine_viewers (
  machine_id BIGINT      NOT NULL,
  user_id    BIGINT      NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (machine_id, user_id),
  KEY idx_mv_user (user_id),
  CONSTRAINT fk_mv_machine FOREIGN KEY (machine_id) REFERENCES machines (id) ON DELETE CASCADE,
  CONSTRAINT fk_mv_user    FOREIGN KEY (user_id)    REFERENCES users (id)    ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. products · feature products
--    Catálogo del dueño: qué ES el producto. Sin precio ni existencias.
CREATE TABLE products (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  user_id     BIGINT       NOT NULL,
  name        VARCHAR(100) NOT NULL,
  description VARCHAR(255) NULL,
  image_url   VARCHAR(255) NULL,
  is_active   TINYINT(1)   NOT NULL DEFAULT 1,
  created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_products_user_name UNIQUE (user_id, name),
  CONSTRAINT fk_products_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. lanes · feature lanes
--    Un carril = un botón + un servo. El precio vive aquí (etiqueta del carril).
--    Las existencias NO se guardan: se calculan (vista v_lane_stock).
--    fk_lanes_product es RESTRICT: un producto asignado a un carril no se
--    borra (se desactiva con is_active). No se usa SET NULL porque MySQL no
--    dispara triggers en acciones de FK y quedaría un carril con precio sin producto.
CREATE TABLE lanes (
  id                  BIGINT        NOT NULL AUTO_INCREMENT,
  machine_id          BIGINT        NOT NULL,
  lane_number         INT           NOT NULL COMMENT 'Igual que el botón físico: 1, 2, 3',
  product_id          BIGINT        NULL     COMMENT 'NULL = carril vacío',
  price               DECIMAL(19,2) NULL     COMMENT 'Precio vigente; NULL si no hay producto',
  capacity            INT           NOT NULL DEFAULT 10,
  low_stock_threshold INT           NOT NULL DEFAULT 2 COMMENT 'Avisar con esta cantidad o menos',
  is_enabled          TINYINT(1)    NOT NULL DEFAULT 1,
  created_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_lanes_machine_number UNIQUE (machine_id, lane_number),
  KEY idx_lanes_product (product_id),
  CONSTRAINT fk_lanes_machine FOREIGN KEY (machine_id) REFERENCES machines (id) ON DELETE CASCADE,
  CONSTRAINT fk_lanes_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT,
  CONSTRAINT ck_lanes_number   CHECK (lane_number BETWEEN 1 AND 12),
  CONSTRAINT ck_lanes_capacity CHECK (capacity > 0 AND low_stock_threshold >= 0),
  -- MySQL no deja que product_id esté en un CHECK porque su FK tiene
  -- ON DELETE CASCADE (error 3823). Aquí solo se valida el precio; la regla
  -- "producto y precio van juntos" vive en los triggers de abajo.
  CONSTRAINT ck_lanes_price CHECK (price IS NULL OR price > 0)
) ENGINE=InnoDB;

-- Triggers de lanes. Validan dos reglas en INSERT y UPDATE:
--   1. Producto y precio van juntos: los dos NULL (carril vacío) o los dos con valor.
--   2. El producto de un carril debe ser del mismo dueño que la máquina
--      (así no se repite user_id en lanes).
DELIMITER $$
CREATE TRIGGER trg_lanes_owner_ins BEFORE INSERT ON lanes FOR EACH ROW
BEGIN
  IF (NEW.product_id IS NULL) <> (NEW.price IS NULL) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Producto y precio deben ir juntos (o ninguno)';
  END IF;
  IF NEW.product_id IS NOT NULL AND
     (SELECT user_id FROM products WHERE id = NEW.product_id) <>
     (SELECT user_id FROM machines WHERE id = NEW.machine_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El producto no pertenece al dueño de la máquina';
  END IF;
END$$
CREATE TRIGGER trg_lanes_owner_upd BEFORE UPDATE ON lanes FOR EACH ROW
BEGIN
  IF (NEW.product_id IS NULL) <> (NEW.price IS NULL) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Producto y precio deben ir juntos (o ninguno)';
  END IF;
  IF NEW.product_id IS NOT NULL AND
     (SELECT user_id FROM products WHERE id = NEW.product_id) <>
     (SELECT user_id FROM machines WHERE id = NEW.machine_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El producto no pertenece al dueño de la máquina';
  END IF;
END$$
DELIMITER ;

-- 6. stock_movements · feature inventory
--    Movimientos MANUALES: recarga, ajuste, merma. Las ventas no se anotan
--    aquí (ya están en sales). Sin user_id: quien mueve inventario es el
--    dueño de la máquina, y eso ya se deduce de lanes -> machines.
CREATE TABLE stock_movements (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  lane_id        BIGINT       NOT NULL,
  movement_type  ENUM('RESTOCK','ADJUSTMENT','WASTE') NOT NULL,
  quantity_delta INT          NOT NULL COMMENT 'Positivo suma, negativo resta',
  reason         VARCHAR(160) NULL,
  created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_sm_lane_created (lane_id, created_at),
  CONSTRAINT fk_sm_lane FOREIGN KEY (lane_id) REFERENCES lanes (id) ON DELETE CASCADE,
  CONSTRAINT ck_sm_delta CHECK (
    quantity_delta <> 0 AND (
      (movement_type = 'RESTOCK' AND quantity_delta > 0) OR
      (movement_type = 'WASTE'   AND quantity_delta < 0) OR
       movement_type = 'ADJUSTMENT')
  )
) ENGINE=InnoDB;

-- 7. sales · feature sales
--    Un renglón por intento de venta, se pague o no.
--    CREATED -> QR_SHOWN -> PAID -> DELIVERED
--    QR_SHOWN -> EXPIRED   |   PAID -> DELIVERY_FAILED
--    EXPIRED -> PAID_AFTER_EXPIRY
--    CREATED / QR_SHOWN -> CANCELLED (la canceló el dispositivo; si luego llega
--    el pago pasa a PAID_AFTER_EXPIRY y queda como devolución pendiente).
--    PAID -> DELIVERY_FAILED también ocurre solo, con auto_closed = 1, cuando el
--    dispositivo no confirma la entrega a tiempo; un reporte tardío lo corrige.
--    Vencimiento (regla del backend, no de la BD): la venta pasa a EXPIRED
--      SOLO cuando ya venció su QR, es decir NOW() > codi_charges.expires_at
--      + margen (unos segundos de tolerancia por el retraso del webhook).
--      Mientras el QR siga pagable la venta se queda en QR_SHOWN, aunque la
--      pantalla ya no lo muestre. Así un pago que llega a tiempo nunca cae
--      como tardío; LATE solo queda para avisos que llegan después del margen.
--      Pago tardío: Pey confirmó el pago cuando la venta ya había vencido.
--      NO se suelta el producto (la máquina ya puede estar en otra venta);
--      el panel lo muestra como devolución pendiente. closed_at conserva la
--      hora del vencimiento.
--    Devoluciones: se registran por PAGO en codi_payments (no aquí), porque
--      un mismo QR puede pagarse más de una vez y a veces solo hay que
--      devolver el pago extra de una venta que sí se entregó.
--    La máquina se obtiene por lane_id. amount es la "foto" del precio.
--    paid_at = cuando el backend aceptó el pago y marcó la venta como pagada
--      (llegada del webhook). La hora que reporta Pey (datePaid) vive en
--      codi_payments.paid_at; son dos hechos distintos.
--    Una sola venta activa por carril: active_lane_id solo tiene valor
--      mientras la venta está en CREATED, QR_SHOWN o PAID, y es UNIQUE. Así
--      no se cobra dos veces el mismo producto ni se suelta para otro cliente.
--      Que la máquina entera tenga una sola venta activa lo valida el backend.
--    Las FKs usan RESTRICT: no se puede borrar un carril o producto que ya
--      tiene ventas (el historial de dinero no se pierde). Para dar de baja
--      se usa is_active (products / machines) o is_enabled (lanes).
CREATE TABLE sales (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  lane_id     BIGINT        NOT NULL,
  product_id  BIGINT        NOT NULL COMMENT 'Producto vendido; el carril puede cambiar después',
  amount      DECIMAL(19,2) NOT NULL,
  status      ENUM('CREATED','QR_SHOWN','PAID','DELIVERED','DELIVERY_FAILED','EXPIRED',
                   'PAID_AFTER_EXPIRY','CANCELLED')  -- debe existir igual en el enum de Java
              NOT NULL DEFAULT 'CREATED',
  qr_shown_at DATETIME(6)   NULL,
  paid_at     DATETIME(6)   NULL COMMENT 'Cuando el backend aceptó el pago; NULL = sin pagar',
  closed_at   DATETIME(6)   NULL COMMENT 'Se llena al llegar a DELIVERED, DELIVERY_FAILED o EXPIRED (PAID_AFTER_EXPIRY lo conserva)',
  created_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  auto_closed TINYINT(1)    NOT NULL DEFAULT 0 COMMENT 'La cerro el backend porque el dispositivo no confirmo la entrega',
  active_lane_id BIGINT AS (IF(status IN ('CREATED','QR_SHOWN','PAID'), lane_id, NULL)) STORED,
  PRIMARY KEY (id),
  CONSTRAINT uq_sales_active_lane UNIQUE (active_lane_id),
  KEY idx_sales_lane_status (lane_id, status),
  KEY idx_sales_status_created (status, created_at),
  KEY idx_sales_created (created_at),
  KEY idx_sales_product (product_id),
  CONSTRAINT fk_sales_lane    FOREIGN KEY (lane_id)    REFERENCES lanes (id)    ON DELETE RESTRICT,
  CONSTRAINT fk_sales_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT,
  CONSTRAINT ck_sales_amount  CHECK (amount > 0),
  CONSTRAINT ck_sales_qr CHECK (
    (status = 'CREATED' AND qr_shown_at IS NULL)
    OR (status <> 'CREATED' AND qr_shown_at IS NOT NULL)
  ),
  -- PAID_AFTER_EXPIRY sí tiene paid_at (el dinero entró) y también closed_at.
  CONSTRAINT ck_sales_paid CHECK (
    (status IN ('PAID','DELIVERED','DELIVERY_FAILED','PAID_AFTER_EXPIRY') AND paid_at IS NOT NULL)
    OR (status NOT IN ('PAID','DELIVERED','DELIVERY_FAILED','PAID_AFTER_EXPIRY') AND paid_at IS NULL)
  ),
  CONSTRAINT ck_sales_closed  CHECK (
    (status IN ('DELIVERED','DELIVERY_FAILED','EXPIRED','PAID_AFTER_EXPIRY','CANCELLED') AND closed_at IS NOT NULL)
    OR (status NOT IN ('DELIVERED','DELIVERY_FAILED','EXPIRED','PAID_AFTER_EXPIRY','CANCELLED') AND closed_at IS NULL)
  )
) ENGINE=InnoDB;

-- 8. codi_charges · feature charges
--    El QR CoDi que crea Pey para cada venta (POST /codi/qr). Se llama
--    codi_charges porque "payments" ya existe en la API (transferencias
--    entre wallets).
--    Reglas de Pey (OpenAPI 2026-10-20):
--      * Mandar SIEMPRE expiration = 360 (mínimo). Con 0 (valor por defecto)
--        el QR NUNCA vence.
--      * No hay forma de cancelar un QR: sigue pagable hasta expires_at,
--        incluso después de pagarse una vez.
--      * Mandar metadata.saleId = sales.id. Pey lo regresa dentro de
--        metadata.externalMetadata (no como metadata.saleId).
--      * El webhook trae codiQrId = external_id: con eso se liga el pago al
--        cobro y a la venta, sin depender de la metadata.
--      * El webhook NO trae amountBreakdown. Al recibirlo, el backend consulta
--        GET /transaction/{transactionId} (confirma el pago con Pey) y de ahí
--        toma amountBreakdown.base para codi_payments.amount.
--    expires_at manda sobre el vencimiento de la venta: el job que pasa
--    ventas a EXPIRED busca QR_SHOWN con expires_at + margen < NOW()
--    (por eso el índice idx_cc_expires).
--    fk_cc_sale es RESTRICT: un cobro (y sus pagos) no se borra con la venta.
CREATE TABLE codi_charges (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  sale_id     BIGINT       NOT NULL,
  external_id VARCHAR(100) NOT NULL COMMENT 'IDC de Banxico: campo id de la respuesta de POST /codi/qr',
  qr_content  TEXT         NOT NULL COMMENT 'Campo qrString de la respuesta; se dibuja como QR',
  expires_at  DATETIME(6)  NOT NULL COMMENT 'Lo calcula el backend: creación + expiration (360 s)',
  created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_cc_sale     UNIQUE (sale_id),
  CONSTRAINT uq_cc_external UNIQUE (external_id),
  KEY idx_cc_expires (expires_at),
  CONSTRAINT fk_cc_sale FOREIGN KEY (sale_id) REFERENCES sales (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8b. codi_payments · feature charges
--     Un renglón por CADA pago que Pey reporta para un QR (un QR puede
--     pagarse más de una vez mientras no venza). transaction_id es la llave
--     contra duplicados: si llega dos veces el mismo, es un reenvío y se ignora.
--     outcome dice qué hizo el backend con el pago:
--       APPLIED   = pagó la venta (sale -> PAID) y se ordenó soltar el producto.
--       LATE      = llegó con la venta ya EXPIRED (sale -> PAID_AFTER_EXPIRY).
--                   No se suelta nada; se debe devolver.
--       DUPLICATE = pago extra a un QR que ya estaba pagado. No se suelta
--                   nada; se debe devolver.
--       AMOUNT_MISMATCH = amount (base) distinto de sales.amount. NO paga la
--                   venta (su estado no cambia) y no se suelta nada; se
--                   debe devolver. Se revisa ANTES que los demás casos: un
--                   monto distinto siempre es AMOUNT_MISMATCH, llegue a
--                   tiempo, tarde o repetido. Como no es pago principal, el
--                   QR sigue pudiendo recibir el pago correcto.
--     Devoluciones: Pey NO tiene endpoint de devoluciones. El dueño devuelve
--     a mano por SPEI y lo registra en refunded_at / refund_reference.
--     Un APPLIED solo se devuelve si su venta terminó en DELIVERY_FAILED
--     (eso lo valida el backend: un CHECK no puede leer otra tabla).
CREATE TABLE codi_payments (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  codi_charge_id   BIGINT        NOT NULL,
  transaction_id   VARCHAR(40)   NOT NULL COMMENT 'transactionId de Pey (ULID)',
  amount           DECIMAL(19,2) NOT NULL COMMENT 'amountBreakdown.base de GET /transaction/{id}: se compara con sales.amount',
  amount_total     DECIMAL(19,2) NOT NULL COMMENT 'amount de Pey (webhook o GET /transaction): total que pagó el cliente',
  tracking_key     VARCHAR(50)   NULL     COMMENT 'metadata.trackingKey (clave de rastreo); útil para devolver',
  paid_at          DATETIME(6)   NOT NULL COMMENT 'datePaid de Pey (Unix en segundos) convertido',
  outcome          ENUM('APPLIED','LATE','DUPLICATE','AMOUNT_MISMATCH') NOT NULL,
  refunded_at      DATETIME(6)   NULL     COMMENT 'Cuando el dueño devolvió el dinero; NULL = no devuelto',
  refund_reference VARCHAR(100)  NULL     COMMENT 'Clave de rastreo SPEI de la devolución o nota del dueño',
  received_at      DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  -- Solo UN pago principal (APPLIED o LATE) por QR; el resto son DUPLICATE
  -- o AMOUNT_MISMATCH (estos no cuentan como principal).
  main_charge_id   BIGINT AS (IF(outcome IN ('APPLIED','LATE'), codi_charge_id, NULL)) STORED,
  PRIMARY KEY (id),
  CONSTRAINT uq_cp_transaction UNIQUE (transaction_id),
  CONSTRAINT uq_cp_main_payment UNIQUE (main_charge_id),
  KEY idx_cp_charge (codi_charge_id),
  KEY idx_cp_refund (outcome, refunded_at),
  -- Sin ON DELETE CASCADE a propósito: MySQL no permite CASCADE en una
  -- columna que usa una columna generada, y además un registro de dinero
  -- no debe borrarse en cascada.
  CONSTRAINT fk_cp_charge FOREIGN KEY (codi_charge_id) REFERENCES codi_charges (id),
  CONSTRAINT ck_cp_amount CHECK (amount > 0 AND amount_total >= amount),
  CONSTRAINT ck_cp_refund_ref CHECK (refunded_at IS NOT NULL OR refund_reference IS NULL)
) ENGINE=InnoDB;

-- 9. webhook_events · feature webhooks
--    Bitácora de cada aviso de Pey (auditoría y depuración).
--    Pey firma con Standard Webhooks: headers webhook-id, webhook-timestamp
--    y webhook-signature. La firma se valida sobre raw_body SIN parsear.
--    Contra duplicados hay dos candados:
--      * external_event_id (header webhook-id) es UNIQUE: un reenvío del
--        mismo aviso choca aquí.
--      * codi_payments.transaction_id es UNIQUE: un mismo pago no se
--        registra dos veces aunque llegue por webhook y por consulta.
CREATE TABLE webhook_events (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  codi_charge_id    BIGINT       NULL COMMENT 'NULL si no se pudo ligar a un cobro',
  external_event_id VARCHAR(100) NULL COMMENT 'Header webhook-id (clave de idempotencia de Pey)',
  webhook_timestamp BIGINT       NULL COMMENT 'Header webhook-timestamp (Unix en segundos)',
  webhook_signature VARCHAR(500) NULL COMMENT 'Header webhook-signature, tal cual',
  raw_body          MEDIUMTEXT   NOT NULL,
  signature_valid   TINYINT(1)   NOT NULL,
  processing_status ENUM('RECEIVED','PROCESSED','IGNORED','REJECTED','ERROR') NOT NULL DEFAULT 'RECEIVED',
  error_message     VARCHAR(255) NULL,
  received_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  processed_at      DATETIME(6)  NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_we_external_event UNIQUE (external_event_id),
  KEY idx_we_charge (codi_charge_id),
  CONSTRAINT fk_we_charge FOREIGN KEY (codi_charge_id) REFERENCES codi_charges (id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 10. machine_events · feature machines
--     Salud del dispositivo: reinicios, WiFi, fallas de servo o sensor.
CREATE TABLE machine_events (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  machine_id BIGINT       NOT NULL,
  event_type ENUM('BOOT','ONLINE','OFFLINE','WIFI_RECONNECT','SERVO_ERROR','SENSOR_ERROR','OTHER') NOT NULL,
  message    VARCHAR(255) NULL,
  created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_me_machine_created (machine_id, created_at),
  CONSTRAINT fk_me_machine FOREIGN KEY (machine_id) REFERENCES machines (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 11. ai_recommendations · feature recommendations (Propuesta A, OPCIONAL)
--     Si no se elige la Propuesta A, queda vacía sin estorbar.
CREATE TABLE ai_recommendations (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  lane_id        BIGINT        NOT NULL COMMENT 'Carril recomendado',
  product_id     BIGINT        NOT NULL COMMENT 'Producto recomendado en ese momento (el carril puede cambiar)',
  user_prompt    VARCHAR(255)  NULL,
  model_response VARCHAR(1000) NOT NULL,
  created_at     DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_air_lane_created (lane_id, created_at),
  KEY idx_air_product (product_id),
  CONSTRAINT fk_air_lane    FOREIGN KEY (lane_id)    REFERENCES lanes (id)    ON DELETE CASCADE,
  CONSTRAINT fk_air_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- VISTAS (solo lectura) para el panel.
-- Consúltenlas con @Query(nativeQuery = true) y proyecciones; NO las
-- mapeen como @Entity porque ddl-auto=update intentaría crear una tabla.
-- Los días se agrupan con la zona horaria del servidor (LocalDateTime.now()).
-- =====================================================================

-- Existencias = movimientos manuales - ventas que ya consumieron producto.
-- DELIVERY_FAILED no cuenta: el producto sigue dentro de la máquina.
-- PAID_AFTER_EXPIRY tampoco: se pagó, pero el producto nunca salió.
-- Las alertas (LOW_STOCK / EMPTY) NO se guardan en una tabla: el backend las
-- emite cuando stock_status cambia de OK a LOW o de LOW a EMPTY tras una venta.
-- reserved = venta activa (CREATED / QR_SHOWN / PAID); el stock solo baja con
-- DELIVERED. available es lo que se puede vender. Antes de crear una venta el backend exige available > 0.
CREATE OR REPLACE VIEW v_lane_stock AS
SELECT t.*,
       t.stock - t.reserved AS available,
       CASE WHEN t.stock <= 0 THEN 'EMPTY'
            WHEN t.stock <= t.low_stock_threshold THEN 'LOW'
            ELSE 'OK' END AS stock_status
FROM (
  SELECT l.id AS lane_id, l.machine_id, l.lane_number, l.product_id,
         p.name AS product_name, l.price, l.capacity, l.low_stock_threshold, l.is_enabled,
         CAST(
           COALESCE((SELECT SUM(sm.quantity_delta) FROM stock_movements sm WHERE sm.lane_id = l.id), 0)
           - (SELECT COUNT(*) FROM sales s
               WHERE s.lane_id = l.id AND s.status = 'DELIVERED')
         AS SIGNED) AS stock,
         (SELECT COUNT(*) FROM sales s
           WHERE s.lane_id = l.id AND s.status IN ('CREATED','QR_SHOWN','PAID')) AS reserved
  FROM lanes l
  LEFT JOIN products p ON p.id = l.product_id
) t;

-- Resumen de pagos por venta (apoyo para las vistas de abajo).
--   main_refunded:  el pago principal (APPLIED/LATE) ya se devolvió.
--   pending_*:      pagos LATE, DUPLICATE o AMOUNT_MISMATCH que aún no se devuelven.
--   refunded_*:     pagos ya devueltos, de cualquier tipo.
CREATE OR REPLACE VIEW v_sale_payments AS
SELECT c.sale_id,
       MAX(p.outcome IN ('APPLIED','LATE') AND p.refunded_at IS NOT NULL) AS main_refunded,
       SUM(p.outcome IN ('LATE','DUPLICATE','AMOUNT_MISMATCH') AND p.refunded_at IS NULL) AS pending_count,
       SUM(CASE WHEN p.outcome IN ('LATE','DUPLICATE','AMOUNT_MISMATCH') AND p.refunded_at IS NULL
                THEN p.amount ELSE 0 END)                                 AS pending_amount,
       SUM(p.refunded_at IS NOT NULL)                                     AS refunded_count,
       SUM(CASE WHEN p.refunded_at IS NOT NULL THEN p.amount ELSE 0 END)  AS refunded_amount
FROM codi_payments p
JOIN codi_charges c ON c.id = p.codi_charge_id
GROUP BY c.sale_id;

CREATE OR REPLACE VIEW v_daily_sales AS
SELECT l.machine_id,
       DATE(s.created_at) AS sale_date,
       COUNT(*) AS attempts,
       SUM(s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')) AS paid_count,
       -- revenue: lo cobrado que se queda el dueño (un DELIVERY_FAILED devuelto ya no cuenta).
       SUM(CASE WHEN s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')
                 AND COALESCE(sp.main_refunded, 0) = 0 THEN s.amount ELSE 0 END) AS revenue,
       SUM(s.status = 'DELIVERED')         AS delivered_count,
       SUM(s.status = 'DELIVERY_FAILED')   AS delivery_failed_count,
       SUM(s.status = 'EXPIRED')           AS expired_count,
       SUM(s.status = 'PAID_AFTER_EXPIRY') AS paid_after_expiry_count,
       -- Pagos tardíos, dobles y con monto distinto: el dinero entró pero se debe devolver, por
       -- eso NO se suman en revenue; se muestran aparte. Dejan de estar
       -- "pendientes" en cuanto se llena codi_payments.refunded_at.
       COALESCE(SUM(sp.pending_count), 0)   AS pending_refund_count,
       COALESCE(SUM(sp.pending_amount), 0)  AS pending_refund_amount,
       COALESCE(SUM(sp.refunded_count), 0)  AS refunded_count,
       COALESCE(SUM(sp.refunded_amount), 0) AS refunded_amount
FROM sales s
JOIN lanes l ON l.id = s.lane_id
LEFT JOIN v_sale_payments sp ON sp.sale_id = s.id
GROUP BY l.machine_id, DATE(s.created_at);

CREATE OR REPLACE VIEW v_product_sales AS
SELECT l.machine_id, s.product_id, p.name AS product_name,
       COUNT(*)      AS units_sold,
       SUM(s.amount) AS revenue
FROM sales s
JOIN lanes l    ON l.id = s.lane_id
JOIN products p ON p.id = s.product_id
LEFT JOIN v_sale_payments sp ON sp.sale_id = s.id
WHERE s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')
  AND COALESCE(sp.main_refunded, 0) = 0   -- lo devuelto no es venta
GROUP BY l.machine_id, s.product_id, p.name;

CREATE OR REPLACE VIEW v_sales_detail AS
SELECT s.id AS sale_id, l.machine_id, m.name AS machine_name,
       l.lane_number, p.name AS product_name, s.amount, s.status,
       s.created_at, s.paid_at, s.closed_at,
       mp.transaction_id, mp.paid_at AS pey_paid_at, mp.refunded_at,
       COALESCE(sp.pending_count, 0) AS pending_refund_count,
       CASE WHEN s.status = 'DELIVERED' AND s.paid_at IS NOT NULL
            THEN TIMESTAMPDIFF(MICROSECOND, s.paid_at, s.closed_at) / 1000000
       END AS seconds_paid_to_delivered
FROM sales s
JOIN lanes l    ON l.id = s.lane_id
JOIN machines m ON m.id = l.machine_id
JOIN products p ON p.id = s.product_id
LEFT JOIN codi_charges c   ON c.sale_id = s.id
LEFT JOIN codi_payments mp ON mp.codi_charge_id = c.id AND mp.outcome IN ('APPLIED','LATE')
LEFT JOIN v_sale_payments sp ON sp.sale_id = s.id;

-- Lista para la sección "Devoluciones" del panel: un renglón por pago.
--   PENDING  = LATE, DUPLICATE o AMOUNT_MISMATCH sin devolver (hay que devolver).
--   REVIEW   = pago de una venta DELIVERY_FAILED: el dueño revisa si el
--              producto sí cayó (falla del sensor) o si devuelve.
--   DONE     = ya devuelto.
CREATE OR REPLACE VIEW v_refunds AS
SELECT cp.id AS payment_id, s.id AS sale_id, l.machine_id, l.lane_number,
       s.status AS sale_status, cp.outcome, cp.amount, cp.amount_total,
       cp.transaction_id, cp.tracking_key, cp.paid_at,
       cp.refunded_at, cp.refund_reference,
       CASE WHEN cp.refunded_at IS NOT NULL THEN 'DONE'
            WHEN cp.outcome IN ('LATE','DUPLICATE','AMOUNT_MISMATCH') THEN 'PENDING'
            ELSE 'REVIEW' END AS refund_status
FROM codi_payments cp
JOIN codi_charges c ON c.id = cp.codi_charge_id
JOIN sales s        ON s.id = c.sale_id
JOIN lanes l        ON l.id = s.lane_id
WHERE cp.outcome IN ('LATE','DUPLICATE','AMOUNT_MISMATCH')
   OR cp.refunded_at IS NOT NULL
   OR (cp.outcome = 'APPLIED' AND s.status = 'DELIVERY_FAILED');

-- =====================================================================
-- ESTADO DE LOS AVISOS · feature notifications
--   Guardan lo ya avisado para no repetir ni perder avisos al reiniciar la API.
-- =====================================================================

-- alert_lane_state: último nivel de stock visto por carril (OK / LOW / EMPTY).
CREATE TABLE alert_lane_state (
  lane_id      BIGINT      NOT NULL,
  stock_status VARCHAR(10) NOT NULL,
  updated_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (lane_id),
  CONSTRAINT chk_als_status CHECK (stock_status IN ('OK','LOW','EMPTY')),
  CONSTRAINT fk_als_lane FOREIGN KEY (lane_id) REFERENCES lanes (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- alert_refund_notified: pagos con devolución pendiente que ya se avisaron.
CREATE TABLE alert_refund_notified (
  payment_id  BIGINT      NOT NULL,
  notified_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (payment_id),
  CONSTRAINT fk_arn_payment FOREIGN KEY (payment_id) REFERENCES codi_payments (id) ON DELETE CASCADE
) ENGINE=InnoDB;
