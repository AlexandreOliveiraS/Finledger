# FinLedger — aplicação robusta e escalável para o segmento financeiro

Projeto full‑stack para demonstrar **arquitetura segura, idempotência, consistência transacional** e **boas práticas** no ecossistema Java (Spring Boot 3 + Java 21) com **frontend React**.

## O que está implementado

- **Contas** (CRUD mínimo) e **Transferências** com **idempotência** (`Idempotency-Key`), **double‑entry ledger** (lançamentos de débito e crédito) e **consistência** via transações e optimistic locking.
- **Autenticação** JWT (Resource Server, HMAC). Endpoint `/auth/token` para emitir token de desenvolvimento.
- **OpenAPI** já embutido (Swagger UI).
- **PostgreSQL** via Docker Compose.
- **Dashboard React** (Vite) para demonstrar o fluxo ponta‑a‑ponta.

## Como rodar (dev, local)

1) Banco de dados:
```bash
docker compose up -d db
```

2) Backend:
```bash
cd backend
export FINLEDGER_JWT_SECRET="troque-isto"
./mvnw spring-boot:run
# Swagger: http://localhost:8080/swagger-ui
```

3) Frontend:
```bash
cd ../frontend
npm install
npm run dev
# App: http://localhost:5173
```

## Próximos passos (para currículo/entrevista)

- **Resiliência**: retry/circuit breaker (Resilience4j) nas integrações externas (ex.: antifraude).
- **Observabilidade**: Micrometer + Prometheus + OpenTelemetry tracing.
- **Mensageria/Eventos**: Outbox + Kafka para publicar eventos de transferência e assinar reconciliação.
- **Auditoria/FGA**: trilhas completas por usuário/ação e feature flags (Togglz/Unleash).
- **Segurança**: normas OWASP, rotação de segredos, política de roles, rate limiting e detecção básica de fraude.
- **Escalabilidade**: stateless services, horizontal scale, índices e *partitioning* em tables de ledger.

## Estrutura
```
finledger/
  backend/  # Spring Boot (API + domínio)
  frontend/ # React (dashboard)
  docker-compose.yml
```
