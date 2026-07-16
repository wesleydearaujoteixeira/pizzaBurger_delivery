-- O cadastro e o login passaram a normalizar o e-mail (trim + minusculas).
-- Normaliza os existentes, pulando os raros casos em que ja exista outra
-- conta com o mesmo e-mail em caixa diferente (nao violar o UNIQUE).
UPDATE users u
SET email = lower(trim(email))
WHERE email <> lower(trim(email))
  AND NOT EXISTS (
      SELECT 1 FROM users u2
      WHERE u2.email = lower(trim(u.email)) AND u2.id <> u.id
  );
