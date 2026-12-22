# Backend Walkthrough (Class by Class)

## Application Entry
- **`TicketAnalyzerApplication`**: Standard `@SpringBootApplication` annotated with `@EnableConfigurationProperties(LLMProperties.class)` so `app.llm.*` settings are bound cleanly at startup.

## Configuration (`config/`)
- **`LLMProperties`**: Holds `provider`, `apiUrl`, `model`, `apiKey`, and `timeoutSeconds`. Defaults to `mock` so no external key is needed for local demos.
- **`SecurityConfig`**:
  - Configures stateless HTTP Basic Auth (`SessionCreationPolicy.STATELESS`).
  - Loads users from `UserRepository` with `BCryptPasswordEncoder`.
  - Uses a custom JSON `AuthenticationEntryPoint` so failed logins return clean JSON `401` responses.
  - Configures CORS using `app.cors.allowed-origins`.
  - Permits `/api/health` and `/h2-console/**` while requiring auth on `/api/**`.
- **`DataInitializer`**: `CommandLineRunner` that seeds `alice` (7 tickets) and `bob` (1 ticket) once on startup if the database is empty. Every seeded ticket's priority is computed via `PriorityService`.

## Entities (`entity/`) & Enums (`enums/`)
- **`User`**: Support agent or admin (`id`, `username`, `email`, `fullName`, `password`, `role`).
- **`Ticket`**: Incident record linked to `assignedTo` (`@ManyToOne User`) and optionally to `analysis` (`@OneToOne(mappedBy = "ticket", cascade = ALL, orphanRemoval = true)`). Uses `@PrePersist`/`@PreUpdate` timestamps.
- **`TicketAnalysis`**: Persists AI results with `llmSuggestedPriority` and `calculatedPriority` kept in separate columns, plus `rootCausesJson` and `recommendedActionsJson` serialized via Jackson.

## DTOs (`dto/`)
Java `record` types keep API contracts concise and decoupled from JPA entities:
- `UserSummaryResponse`
- `TicketResponse`
- `AnalysisRequest` (with Jakarta Validation annotations)
- `AnalysisResponse`
- `RootCauseResponse`

## Services (`service/`)
- **`PriorityService`**: Pure, deterministic `switch` expression implementing all 16 cells of the Impact × Urgency matrix.
- **`UserService`**: Resolves the currently authenticated `User` directly from Spring Security's `Authentication` object.
- **`TicketService`**: Returns assigned tickets (with search/filter support) and enforces owner-or-admin authorization in `getAuthorizedTicketEntity`.
- **`LLMService`**:
  - Dispatches to `mock` or OpenAI-compatible Chat Completions via Spring `RestClient` with explicit connect/read timeouts.
  - Builds a controlled system + user prompt requiring strict JSON.
  - Strips optional markdown fences, parses with Jackson `ObjectMapper`, and validates every required field.
- **`AnalysisService`**: Coordinates preview (`analyzeTicket`), persistence (`saveAnalysis`), retrieval (`getSavedAnalysis`), and reset (`resetAnalysis` without deleting the ticket).

## Controllers (`controller/`)
- **`HealthController`**: `GET /api/health`
- **`AuthController`**: `GET /api/auth/me`
- **`TicketController`**: `GET /api/tickets/assigned`, `GET /api/tickets/{id}`
- **`AnalysisController`**: `POST /api/tickets/{id}/analyze`, `POST /api/tickets/{id}/save-analysis`, `GET /api/tickets/{id}/analysis`, `DELETE /api/tickets/{id}/analysis`

## Exception Handling (`exception/`)
- `ResourceNotFoundException` → `404`
- `AccessDeniedException` → `403`
- `MethodArgumentNotValidException` → `400` (with field-level `details` map)
- `LLMServiceException` → `502`
- Fallback `Exception` → `500`
