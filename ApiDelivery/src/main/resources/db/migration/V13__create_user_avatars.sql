-- Foto de perfil enviada pelo usuario, persistida no banco como as
-- imagens de produto (tabela propria para nao carregar o blob junto
-- das consultas de usuario).
CREATE TABLE user_avatars (
    id           BIGSERIAL PRIMARY KEY,
    uuid         UUID        NOT NULL UNIQUE,
    user_id      BIGINT      NOT NULL UNIQUE REFERENCES users (id),
    content_type VARCHAR(50) NOT NULL,
    data         BYTEA       NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at   TIMESTAMPTZ
);
