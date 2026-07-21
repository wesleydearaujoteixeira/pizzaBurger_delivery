-- Personalizacao de pizza no item do pedido:
--   border                 -> borda recheada (enum PizzaBorder, ex.: CHEDDAR)
--   half_flavor_product_id -> segundo sabor do meio a meio (FK opcional)
--   half_flavor_name       -> nome do segundo sabor no momento do pedido
-- DEFAULT 'NONE' preenche os pedidos antigos; a entidade sempre envia um valor.
ALTER TABLE order_items
    ADD COLUMN border                 VARCHAR(20)  NOT NULL DEFAULT 'NONE',
    ADD COLUMN half_flavor_product_id BIGINT       REFERENCES products (id),
    ADD COLUMN half_flavor_name       VARCHAR(120);
