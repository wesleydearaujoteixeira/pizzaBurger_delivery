-- Estimativa de entrega definida pelo admin ao confirmar o pedido
ALTER TABLE orders
    ADD COLUMN estimated_minutes    INT,
    ADD COLUMN estimated_delivery_at TIMESTAMPTZ;
