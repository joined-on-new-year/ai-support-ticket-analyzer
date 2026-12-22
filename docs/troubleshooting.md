# Troubleshooting Guide

## Backend Issues

### 1. Port 8080 already in use
```bash
# Override port via environment variable
SERVER_PORT=8081 mvn spring-boot:run
```
Or stop the process occupying port 8080:
```bash
lsof -i :8080
kill -9 <PID>
```

### 2. `401 Unauthorized` on every API call
- Check that HTTP Basic Auth is enabled with valid seed credentials (`alice` / `agent123` or `bob` / `agent123`).
- In Postman, set **Authorization → Type: Basic Auth**.

### 3. `403 Forbidden` when opening a ticket
- `alice` owns tickets `1–7`; `bob` owns ticket `8`. Accessing another agent's ticket is intentionally blocked.

### 4. `502 Bad Gateway` — AI Analysis Error
- If `LLM_PROVIDER` is set to `openai` or `compatible`, verify:
  - `LLM_API_KEY` is exported in the same terminal session where Spring Boot runs.
  - `LLM_API_URL` is reachable and uses the OpenAI Chat Completions format.
  - `LLM_TIMEOUT_SECONDS` is sufficient (default `20`).
- To work offline without an API key, set `LLM_PROVIDER=mock`.

### 5. H2 Console shows a blank page or refuses to connect
- Ensure `SecurityConfig` allows `/h2-console/**` and sets `headers.frameOptions(sameOrigin)`.
- Use JDBC URL: `jdbc:h2:mem:ticketanalyzerdb`, User: `sa`, Password: *(empty)*.

## Frontend Issues

### 6. Network Error / CORS blocked
- Confirm the backend is running on `http://localhost:8080`.
- When running Vite via `npm run dev`, requests go through the `/api` proxy in `vite.config.ts`.
- If setting `VITE_API_BASE_URL` directly, ensure that origin is listed in `CORS_ALLOWED_ORIGINS`.

### 7. TypeScript build fails after editing DTOs
- Run `npm run build` in `frontend/` (`tsc -b && vite build`) to catch mismatched interface fields immediately.
- Keep field names in `frontend/src/types/ticket.ts` identical to backend Java records.

### 8. Login credentials rejected on refresh
- Remember the H2 database is **in-memory**: restarting the backend resets all saved analyses back to the initial seed state.
