-- Cadastros pendentes de verificacao de e-mail.
-- A conta em users so e criada depois que o usuario confirma o codigo
-- de 6 digitos enviado para o e-mail dele; aqui guardamos apenas hashes
-- (senha em BCrypt e codigo em BCrypt), nunca valores em texto claro.
CREATE TABLE email_verifications (
    id            BIGSERIAL PRIMARY KEY,
    uuid          UUID         NOT NULL UNIQUE,
    email         VARCHAR(160) NOT NULL UNIQUE,
    name          VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    code_hash     VARCHAR(100) NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL,
    attempts      INT          NOT NULL DEFAULT 0,
    resend_count  INT          NOT NULL DEFAULT 0,
    last_sent_at  TIMESTAMPTZ  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at    TIMESTAMPTZ
);
CREATE INDEX idx_email_verifications_expires ON email_verifications (expires_at);
