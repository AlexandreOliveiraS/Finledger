# FinLedger (Backend)

Spring Boot 3 (Java 21) service for robust, idempotent money transfers with double-entry ledger, JWT auth, and OpenAPI.

## Quick start (dev)

1. Start Postgres (see repo root `docker-compose.yml`) or run your own:
   ```bash
   docker compose up -d db
   ```

2. Export a dev JWT secret:
   ```bash
   export FINLEDGER_JWT_SECRET="change-me-please"
   ```

3. Run the app:
   ```bash
   ./mvnw spring-boot:run
   ```

4. Get a dev token:
   ```bash
   curl -X POST http://localhost:8080/auth/token -H "Content-Type: application/json" -d '{"username":"alexandre"}'
   ```

5. Use APIs with the `Authorization: Bearer <token>` header and idempotency on transfers:

   ```bash
   # Create accounts
   curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json"      -d '{"ownerName":"Alice","currency":"BRL","initialBalance":1000.00}'      http://localhost:8080/api/accounts

   curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json"      -d '{"ownerName":"Bob","currency":"BRL","initialBalance":0.00}'      http://localhost:8080/api/accounts

   # Transfer with idempotency
   curl -X POST http://localhost:8080/api/transfers      -H "Authorization: Bearer $TOKEN"      -H "Idempotency-Key: example-key-123"      -H "Content-Type: application/json"      -d '{"debitAccountId":"<ALICE_ID>","creditAccountId":"<BOB_ID>","amount":100.00,"currency":"BRL"}'
   ```

OpenAPI UI: http://localhost:8080/swagger-ui
