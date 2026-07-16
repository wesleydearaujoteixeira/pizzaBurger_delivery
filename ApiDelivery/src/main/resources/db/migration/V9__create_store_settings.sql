-- Configuracao operacional da loja (linha unica, controlada pelo admin):
-- aberto/fechado, taxa de entrega, pedido minimo e tempo estimado.
CREATE TABLE store_settings (
    id              BIGSERIAL PRIMARY KEY,
    uuid            UUID           NOT NULL UNIQUE,
    open            BOOLEAN        NOT NULL DEFAULT FALSE,
    delivery_fee    NUMERIC(10, 2) NOT NULL,
    min_order       NUMERIC(10, 2) NOT NULL,
    eta_min_minutes INT            NOT NULL,
    eta_max_minutes INT            NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at      TIMESTAMPTZ
);

INSERT INTO store_settings (uuid, open, delivery_fee, min_order, eta_min_minutes, eta_max_minutes)
VALUES (gen_random_uuid(), TRUE, 7.90, 20.00, 40, 60);
