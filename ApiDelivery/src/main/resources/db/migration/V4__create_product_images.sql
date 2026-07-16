-- Imagem do produto armazenada no banco (BYTEA), em tabela separada
-- para nao carregar o blob nas listagens de produtos.
CREATE TABLE product_images (
    id           BIGSERIAL PRIMARY KEY,
    uuid         UUID        NOT NULL UNIQUE,
    product_id   BIGINT      NOT NULL UNIQUE REFERENCES products (id),
    content_type VARCHAR(50) NOT NULL,
    data         BYTEA       NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at   TIMESTAMPTZ
);
