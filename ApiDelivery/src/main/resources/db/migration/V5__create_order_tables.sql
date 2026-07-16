-- Pedidos: snapshot de endereco e precos no momento da compra
CREATE TABLE orders (
    id             BIGSERIAL PRIMARY KEY,
    uuid           UUID           NOT NULL UNIQUE,
    user_id        BIGINT         NOT NULL REFERENCES users (id),
    status         VARCHAR(30)    NOT NULL,
    payment_method VARCHAR(10)    NOT NULL,
    subtotal       NUMERIC(10, 2) NOT NULL,
    delivery_fee   NUMERIC(10, 2) NOT NULL,
    total          NUMERIC(10, 2) NOT NULL,
    street         VARCHAR(120)   NOT NULL,
    number         VARCHAR(20)    NOT NULL,
    complement     VARCHAR(60),
    neighborhood   VARCHAR(80)    NOT NULL,
    city           VARCHAR(80)    NOT NULL,
    note           VARCHAR(300),
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at     TIMESTAMPTZ
);
CREATE INDEX idx_orders_user ON orders (user_id);
CREATE INDEX idx_orders_status ON orders (status) WHERE deleted_at IS NULL;

CREATE TABLE order_items (
    id           BIGSERIAL PRIMARY KEY,
    uuid         UUID           NOT NULL UNIQUE,
    order_id     BIGINT         NOT NULL REFERENCES orders (id),
    product_id   BIGINT         NOT NULL REFERENCES products (id),
    product_name VARCHAR(120)   NOT NULL,
    unit_price   NUMERIC(10, 2) NOT NULL,
    quantity     INT            NOT NULL,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at   TIMESTAMPTZ
);
CREATE INDEX idx_order_items_order ON order_items (order_id);
