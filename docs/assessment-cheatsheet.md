# Assessment Cheatsheet & 4-Hour Strategy

A practical, quick-reference guide designed so you can build a similar Spring Boot + React + LLM application from scratch without AI coding assistants.

---

## 1. Four-Hour Assessment Strategy (240 min)

### Phase 1 — Architecture & Design (35 min)
1. **Requirements Analysis (10 min):** List mandatory vs optional features, screens, roles, and business rules (like a priority matrix).
2. **Entities & Relationships (10 min):** Sketch 3 tables on paper (`User`, main entity `Ticket`, child `TicketAnalysis`). Keep JSON lists in `TEXT` columns if time is tight.
3. **API Contracts (10 min):** Write method + path + request/response DTO fields for every screen action.
4. **Business Rules & AI Contract (5 min):** Write down deterministic rules separately from LLM output JSON schema.

### Phase 2 — Implementation (205 min)
| Block | Duration | Deliverable |
|---|---|---|
| Backend scaffold + H2 + Entities + Repos | 30 min | App starts, tables created in H2 |
| Security + `DataInitializer` | 20 min | HTTP Basic login + seed data |
| Deterministic rule service + Unit test | 15 min | 100% matrix coverage |
| Ticket & Analysis Controllers + DTOs | 35 min | Postman CRUD/workflow working |
| `LLMService` (mock + live `RestClient`) | 25 min | Prompt, Jackson parse, validation |
| React scaffold + API client + Types | 15 min | Login hits `/api/auth/me` |
| Screen 1 (Dashboard + filters) | 25 min | KPI cards, search, table |
| Screens 2 & 3 (Form + AI Results + Save/Reset) | 25 min | Full end-to-end flow |
| Final testing, README & cleanup | 15 min | `mvn test`, `npm run build`, smoke test |

---

## 2. Backend-Only 90-Minute Strategy
1. **0–15 min:** Spring Initializr (Web, JPA, Security, Validation, H2) + `application.yml`.
2. **15–30 min:** Enums, Entities (`User`, `Ticket`, `TicketAnalysis`), Repositories.
3. **30–40 min:** `SecurityConfig` (stateless HTTP Basic, BCrypt, JSON 401) + `DataInitializer`.
4. **40–50 min:** Deterministic `PriorityService` + parameterized JUnit test.
5. **50–65 min:** DTO records, `TicketService`, `TicketController`, `GlobalExceptionHandler`.
6. **65–80 min:** `LLMService` (mock + OpenAI-compatible `RestClient` + Jackson parsing), `AnalysisService`, `AnalysisController`.
7. **80–90 min:** Integration test (`@SpringBootTest` + `MockMvc`) + verify with `mvn test`.

---

## 3. Quick Spring Boot Reference

### Common Annotations
- `@SpringBootApplication` — entry point + component scan
- `@RestController` + `@RequestMapping("/api/...")` — JSON controller
- `@GetMapping`, `@PostMapping`, `@DeleteMapping` — HTTP verbs
- `@PathVariable`, `@RequestParam`, `@Valid @RequestBody` — request binding
- `@Service`, `@Transactional`, `@Transactional(readOnly = true)` — service layer
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- `@Enumerated(EnumType.STRING)` — ALWAYS store enums as strings, never ordinals
- `@ManyToOne(fetch = FetchType.LAZY)`, `@OneToOne(mappedBy = ..., orphanRemoval = true)`
- `@RestControllerAdvice` + `@ExceptionHandler` — centralized error responses

### H2 `application.yml` Minimal Config
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:appdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false
```

### Priority Matrix Pattern (Java 21 `switch`)
```java
return switch (impact) {
    case INDIVIDUAL_USER -> switch (urgency) {
        case LOW -> Priority.P4;
        case MEDIUM -> Priority.P3;
        case HIGH -> Priority.P2;
        case CRITICAL -> Priority.P1;
    };
    // ...remaining rows
};
```

### Calling an LLM with `RestClient`
```java
String body = restClient.post()
        .uri(apiUrl)
        .header("Authorization", "Bearer " + apiKey)
        .contentType(MediaType.APPLICATION_JSON)
        .body(payload)
        .retrieve()
        .body(String.class);

JsonNode content = objectMapper.readTree(body)
        .path("choices").path(0).path("message").path("content");
```

### CORS Bean Pattern
```java
CorsConfiguration config = new CorsConfiguration();
config.setAllowedOrigins(List.of("http://localhost:5173"));
config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
```

### Essential Commands
```bash
# Backend
mvn test                     # Run unit + integration tests
mvn spring-boot:run          # Start on port 8080
mvn clean package -DskipTests # Build JAR

# Frontend
npm install                  # Install deps
npm run dev                  # Dev server on port 5173
npm run build                # TypeScript check + production bundle
```

### Fast Debugging Checklist
- **401:** Check `Authorization` header (Basic Auth).
- **403:** Check owner check (`ticket.getAssignedTo().getId().equals(currentUser.getId())`).
- **404:** Check URL path & whether H2 reset after restart.
- **400:** Check `@Valid` errors in JSON `details` map or enum spelling (`ENTERPRISE_WIDE`, not `Enterprise-wide`).
- **502:** Check `LLM_PROVIDER`, `LLM_API_KEY`, `LLM_API_URL`, or malformed JSON from the model.
- **CORS:** Verify frontend origin matches `app.cors.allowed-origins` or use Vite's `/api` proxy.
