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
  api_key_hash     CHAR(64)     NOT NULL,
  is_active        TINYINT(1)   NOT NULL DEFAULT 1,
  created_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_machines_api_key  UNIQUE (api_key_hash),
  CONSTRAINT uq_machines_user_name UNIQUE (user_id, name),
  CONSTRAINT fk_machines_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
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
  CONSTRAINT fk_lanes_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
  CONSTRAINT ck_lanes_number   CHECK (lane_number BETWEEN 1 AND 12),
  CONSTRAINT ck_lanes_capacity CHECK (capacity > 0 AND low_stock_threshold >= 0),
  CONSTRAINT ck_lanes_product_price CHECK (
    (product_id IS NULL AND price IS NULL)
    OR (product_id IS NOT NULL AND price IS NOT NULL AND price > 0)
  )
) ENGINE=InnoDB;

-- El producto de un carril debe ser del mismo dueño que la máquina.
-- Se valida con triggers para no repetir user_id en lanes.
DELIMITER $$
CREATE TRIGGER trg_lanes_owner_ins BEFORE INSERT ON lanes FOR EACH ROW
BEGIN
  IF NEW.product_id IS NOT NULL AND
     (SELECT user_id FROM products WHERE id = NEW.product_id) <>
     (SELECT user_id FROM machines WHERE id = NEW.machine_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El producto no pertenece al dueño de la máquina';
  END IF;
END$$
CREATE TRIGGER trg_lanes_owner_upd BEFORE UPDATE ON lanes FOR EACH ROW
BEGIN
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
--    La máquina se obtiene por lane_id. amount es la "foto" del precio.
--    paid_at vive aquí (única fuente de verdad del pago); codi_charges ya no lo repite.
CREATE TABLE sales (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  lane_id     BIGINT        NOT NULL,
  product_id  BIGINT        NOT NULL COMMENT 'Producto vendido; el carril puede cambiar después',
  amount      DECIMAL(19,2) NOT NULL,
  status      ENUM('CREATED','QR_SHOWN','PAID','DELIVERED','DELIVERY_FAILED','EXPIRED')
              NOT NULL DEFAULT 'CREATED',
  qr_shown_at DATETIME(6)   NULL,
  paid_at     DATETIME(6)   NULL COMMENT 'Cuando Pey confirmó el pago; NULL = sin pagar',
  closed_at   DATETIME(6)   NULL COMMENT 'Se llena al llegar a DELIVERED, DELIVERY_FAILED o EXPIRED',
  created_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_sales_lane_status (lane_id, status),
  KEY idx_sales_status_created (status, created_at),
  KEY idx_sales_created (created_at),
  KEY idx_sales_product (product_id),
  CONSTRAINT fk_sales_lane    FOREIGN KEY (lane_id)    REFERENCES lanes (id)    ON DELETE CASCADE,
  CONSTRAINT fk_sales_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
  CONSTRAINT ck_sales_amount  CHECK (amount > 0),
  CONSTRAINT ck_sales_qr CHECK (
    (status = 'CREATED' AND qr_shown_at IS NULL)
    OR (status <> 'CREATED' AND qr_shown_at IS NOT NULL)
  ),
  CONSTRAINT ck_sales_paid CHECK (
    (status IN ('PAID','DELIVERED','DELIVERY_FAILED') AND paid_at IS NOT NULL)
    OR (status NOT IN ('PAID','DELIVERED','DELIVERY_FAILED') AND paid_at IS NULL)
  ),
  CONSTRAINT ck_sales_closed  CHECK (
    (status IN ('DELIVERED','DELIVERY_FAILED','EXPIRED') AND closed_at IS NOT NULL)
    OR (status NOT IN ('DELIVERED','DELIVERY_FAILED','EXPIRED') AND closed_at IS NULL)
  )
) ENGINE=InnoDB;

-- 8. codi_charges · feature charges
--    El Mensaje de Cobro CoDi que crea Pey para cada venta. Se llama
--    codi_charges porque "payments" ya existe en la API (transferencias
--    entre wallets). Solo hechos que vienen de Pey; ajustar tras leer su doc.
CREATE TABLE codi_charges (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  sale_id     BIGINT       NOT NULL,
  external_id VARCHAR(100) NOT NULL COMMENT 'Id del cobro en Pey',
  qr_content  TEXT         NOT NULL COMMENT 'Lo que se dibuja como QR',
  expires_at  DATETIME(6)  NULL     COMMENT 'Fin de vigencia del cobro',
  created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_cc_sale     UNIQUE (sale_id),
  CONSTRAINT uq_cc_external UNIQUE (external_id),
  KEY idx_cc_expires (expires_at),
  CONSTRAINT fk_cc_sale FOREIGN KEY (sale_id) REFERENCES sales (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. webhook_events · feature webhooks
--    Bitácora de cada aviso de Pey (auditoría y depuración).
--    La idempotencia NO depende de esta tabla: se logra bloqueando el cobro
--    (findByIdForUpdate, como hace WalletTransfer) y revisando sales.paid_at.
--    raw_body es evidencia opaca: se guarda tal cual para validar la firma.
CREATE TABLE webhook_events (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  codi_charge_id    BIGINT       NULL COMMENT 'NULL si no se pudo ligar a un cobro',
  external_event_id VARCHAR(100) NULL COMMENT 'Solo si Pey manda un id de evento',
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
-- Las alertas (LOW_STOCK / EMPTY) NO se guardan en una tabla: el backend las
-- emite cuando stock_status cambia de OK a LOW o de LOW a EMPTY tras una venta.
CREATE OR REPLACE VIEW v_lane_stock AS
SELECT t.*,
       CASE WHEN t.stock <= 0 THEN 'EMPTY'
            WHEN t.stock <= t.low_stock_threshold THEN 'LOW'
            ELSE 'OK' END AS stock_status
FROM (
  SELECT l.id AS lane_id, l.machine_id, l.lane_number, l.product_id,
         p.name AS product_name, l.price, l.capacity, l.low_stock_threshold, l.is_enabled,
         CAST(
           COALESCE((SELECT SUM(sm.quantity_delta) FROM stock_movements sm WHERE sm.lane_id = l.id), 0)
           - (SELECT COUNT(*) FROM sales s
               WHERE s.lane_id = l.id AND s.status IN ('PAID','DELIVERED'))
         AS SIGNED) AS stock
  FROM lanes l
  LEFT JOIN products p ON p.id = l.product_id
) t;

CREATE OR REPLACE VIEW v_daily_sales AS
SELECT l.machine_id,
       DATE(s.created_at) AS sale_date,
       COUNT(*) AS attempts,
       SUM(s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')) AS paid_count,
       SUM(CASE WHEN s.status IN ('PAID','DELIVERED','DELIVERY_FAILED') THEN s.amount ELSE 0 END) AS revenue,
       SUM(s.status = 'DELIVERED')       AS delivered_count,
       SUM(s.status = 'DELIVERY_FAILED') AS delivery_failed_count,
       SUM(s.status = 'EXPIRED')         AS expired_count
FROM sales s
JOIN lanes l ON l.id = s.lane_id
GROUP BY l.machine_id, DATE(s.created_at);

CREATE OR REPLACE VIEW v_product_sales AS
SELECT l.machine_id, s.product_id, p.name AS product_name,
       COUNT(*)      AS units_sold,
       SUM(s.amount) AS revenue
FROM sales s
JOIN lanes l    ON l.id = s.lane_id
JOIN products p ON p.id = s.product_id
WHERE s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')
GROUP BY l.machine_id, s.product_id, p.name;

CREATE OR REPLACE VIEW v_sales_detail AS
SELECT s.id AS sale_id, l.machine_id, m.name AS machine_name,
       l.lane_number, p.name AS product_name, s.amount, s.status,
       s.created_at, s.paid_at, s.closed_at,
       CASE WHEN s.status = 'DELIVERED' AND s.paid_at IS NOT NULL
            THEN TIMESTAMPDIFF(MICROSECOND, s.paid_at, s.closed_at) / 1000000
       END AS seconds_paid_to_delivered
FROM sales s
JOIN lanes l    ON l.id = s.lane_id
JOIN machines m ON m.id = l.machine_id
JOIN products p ON p.id = s.product_id;
