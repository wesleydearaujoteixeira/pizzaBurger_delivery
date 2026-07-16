-- Catalogo: categorias, produtos, adicionais, tamanhos e sabores de pizza
CREATE TABLE categories (
    id            BIGSERIAL PRIMARY KEY,
    uuid          UUID         NOT NULL UNIQUE,
    name          VARCHAR(80)  NOT NULL UNIQUE,
    slug          VARCHAR(100) NOT NULL UNIQUE,
    icon_name     VARCHAR(50),
    display_order INT          NOT NULL DEFAULT 0,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at    TIMESTAMPTZ
);

CREATE TABLE products (
    id          BIGSERIAL PRIMARY KEY,
    uuid        UUID           NOT NULL UNIQUE,
    category_id BIGINT         NOT NULL REFERENCES categories (id),
    name        VARCHAR(120)   NOT NULL,
    description VARCHAR(600)   NOT NULL,
    type        VARCHAR(20)    NOT NULL,
    base_price  NUMERIC(10, 2) NOT NULL,
    image_url   VARCHAR(500),
    active      BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at  TIMESTAMPTZ
);
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_products_active ON products (active) WHERE deleted_at IS NULL;

CREATE TABLE additionals (
    id         BIGSERIAL PRIMARY KEY,
    uuid       UUID           NOT NULL UNIQUE,
    name       VARCHAR(80)    NOT NULL,
    price      NUMERIC(10, 2) NOT NULL,
    is_crust   BOOLEAN        NOT NULL DEFAULT FALSE,
    active     BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ
);

CREATE TABLE product_additionals (
    product_id    BIGINT NOT NULL REFERENCES products (id),
    additional_id BIGINT NOT NULL REFERENCES additionals (id),
    PRIMARY KEY (product_id, additional_id)
);

CREATE TABLE pizza_sizes (
    id           BIGSERIAL PRIMARY KEY,
    uuid         UUID          NOT NULL UNIQUE,
    name         VARCHAR(40)   NOT NULL,
    slices       INT           NOT NULL,
    max_flavors  INT           NOT NULL,
    price_factor NUMERIC(4, 2) NOT NULL,
    active       BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at   TIMESTAMPTZ
);

CREATE TABLE pizza_flavors (
    id              BIGSERIAL PRIMARY KEY,
    uuid            UUID           NOT NULL UNIQUE,
    name            VARCHAR(80)    NOT NULL UNIQUE,
    ingredients     VARCHAR(400)   NOT NULL,
    reference_price NUMERIC(10, 2) NOT NULL,
    image_url       VARCHAR(500),
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at      TIMESTAMPTZ
);
