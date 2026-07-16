# Delivery — Pizzaria & Hamburgueria

Sistema de delivery completo com backend Java/Spring Boot e frontend React.

## Stack

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 4.0, Spring Security, OAuth2 (Google), JWT (jjwt), JPA, Flyway, PostgreSQL, Redis, Lombok, MapStruct, Bucket4j, SpringDoc |
| Frontend | React 19, Vite, TypeScript, TailwindCSS, React Query, React Hook Form + Zod, Framer Motion, Axios, React Router |
| Infra | Docker Compose, Nginx (proxy reverso + gzip + headers de segurança) |

## Como rodar

### Com Docker (recomendado)
```bash
cp .env.example .env
# edite o .env: gere o JWT_SECRET com `openssl rand -base64 64`
docker compose up --build
# App: http://localhost | Swagger: http://localhost/api/docs
```

### Desenvolvimento local
```bash
# 1. Banco e Redis
docker compose up postgres redis -d

# 2. Backend (requer JDK 21 e Maven)
cd backend
JWT_SECRET=$(openssl rand -base64 64) mvn spring-boot:run

# 3. Frontend
cd frontend
npm install
npm run dev   # http://localhost:5173 (proxy /api -> :8080)
```

### Login com Google
1. Crie credenciais OAuth em https://console.cloud.google.com/apis/credentials
2. Redirect URI: `http://localhost:8080/login/oauth2/code/google`
3. Preencha `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET` no `.env`

## Decisões de arquitetura

- **JWT em cookies HttpOnly** (nunca LocalStorage): imune a roubo por XSS. Access token de 15 min; refresh token de 7 dias com **rotação** — cada uso revoga o anterior. Refresh armazenado como **hash SHA-256** com path restrito a `/api/v1/auth`.
- **Flyway como única fonte do schema** (`ddl-auto: validate`): nada é criado pelo Hibernate. Todas as tabelas têm `uuid`, `created_at`, `updated_at` e `deleted_at` (soft delete).
- **IDs públicos são UUID**; o `id` sequencial nunca sai da API.
- **Rate limit** por IP nos endpoints de auth (Bucket4j) contra brute force.
- **Tratamento global de exceções**: cliente nunca vê stacktrace; mensagens de login são genéricas para não revelar se o email existe.
- **Camadas**: `api/controller` → `application/service` → `domain/repository`. DTOs via MapStruct; entidades nunca são expostas.
- **Frontend**: Axios com `withCredentials` e interceptor que renova a sessão automaticamente em 401 (uma única tentativa, com deduplicação de refresh concorrente).

## Estrutura

```
delivery-system/
├── docker-compose.yml
├── nginx/nginx.conf
├── backend/
│   └── src/main/java/com/delivery/
│       ├── api/controller/        # REST controllers (v1)
│       ├── application/           # services, dtos, mappers
│       ├── domain/                # entities, enums, repositories
│       ├── security/jwt/          # JwtService, TokenProvider, filtro, cookies
│       ├── security/oauth/        # Google OAuth2
│       ├── config/                # SecurityConfig, RateLimit, OpenAPI
│       └── common/exception/      # tratamento global de erros
└── frontend/
    └── src/
        ├── components/ui/  ├── pages/  ├── layouts/  ├── hooks/
        ├── services/       ├── context/ ├── routes/  ├── types/ └── utils/
```

## Roadmap

- [x] **Fase 1 — Fundação**: infra Docker, auth completa (local + Google + JWT com rotação), entidades e migrations, catálogo público, frontend base com dark mode
- [ ] **Fase 2 — Pedidos**: carrinho (montagem de pizza por tamanho/sabores/borda), endereços, checkout, ciclo de status do pedido, painel de pedidos do cliente
- [ ] **Fase 3 — Admin**: dashboard com métricas, CRUD de produtos/categorias/adicionais/combos, cupons, gestão de pedidos em tempo real (WebSocket)
- [ ] **Fase 4 — Pagamentos**: interface `PaymentGateway` (Strategy) com Mercado Pago, Stripe, Pix e dinheiro
- [ ] **Fase 5 — Qualidade e escala**: testes (JUnit/Testcontainers/Vitest), cache Redis, notificações, upload S3/Cloudinary, CI/CD, observabilidade
