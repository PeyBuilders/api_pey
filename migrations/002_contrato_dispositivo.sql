ALTER TABLE sales
  DROP CHECK ck_sales_closed;

ALTER TABLE sales
  MODIFY status ENUM('CREATED','QR_SHOWN','PAID','DELIVERED','DELIVERY_FAILED','EXPIRED',
                     'PAID_AFTER_EXPIRY','CANCELLED') NOT NULL DEFAULT 'CREATED',
  ADD COLUMN auto_closed TINYINT(1) NOT NULL DEFAULT 0 AFTER created_at,
  ADD CONSTRAINT ck_sales_closed CHECK (
    (status IN ('DELIVERED','DELIVERY_FAILED','EXPIRED','PAID_AFTER_EXPIRY','CANCELLED') AND closed_at IS NOT NULL)
    OR (status NOT IN ('DELIVERED','DELIVERY_FAILED','EXPIRED','PAID_AFTER_EXPIRY','CANCELLED') AND closed_at IS NULL)
  );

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
