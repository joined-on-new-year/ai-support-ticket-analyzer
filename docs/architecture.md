# System Architecture

## Overview

The **AI Support Ticket Analyzer** is a full-stack enterprise incident triage application using a clean layered Spring Boot 3 backend, a React + TypeScript frontend, an H2 in-memory database, and a provider-agnostic LLM integration service with deterministic mock fallback.

```mermaid
flowchart LR
    UI["React + TypeScript (Vite)"] -->|HTTP Basic Auth / JSON| SEC["Spring Security Filter Chain"]
    SEC --> CTRL["REST Controllers"]
    CTRL --> SVC["Service Layer"]
    SVC --> PRIO["PriorityService (Deterministic Matrix)"]
    SVC --> LLM["LLMService (Mock / OpenAI-compatible)"]
    SVC --> REPO["JPA Repositories"]
    REPO --> DB[("H2 Database")]
    LLM -->|HTTPS REST + Env API Key| EXT["External LLM Provider"]
```

## Layer Responsibilities

### Backend (`backend/src/main/java/com/ticketanalyzer/`)
| Package | Responsibility |
|---|---|
| `config/` | Security (`SecurityConfig`), CORS, `LLMProperties`, and seed data (`DataInitializer`). |
| `controller/` | Thin REST endpoints (`AuthController`, `TicketController`, `AnalysisController`, `HealthController`). |
| `dto/` | Immutable Java records defining API contracts and Jakarta Validation rules. |
| `entity/` | JPA domain models (`User`, `Ticket`, `TicketAnalysis`) kept separate from DTOs. |
| `enums/` | Type-safe domain enums (`Impact`, `Urgency`, `Priority`, `TicketStatus`, `Role`). |
| `exception/` | Custom exceptions and `GlobalExceptionHandler` returning consistent JSON error bodies. |
| `repository/` | Spring Data JPA interfaces (`UserRepository`, `TicketRepository`, `AnalysisRepository`). |
| `service/` | Business logic (`UserService`, `TicketService`, `PriorityService`, `LLMService`, `AnalysisService`). |

### Frontend (`frontend/src/`)
| Folder | Responsibility |
|---|---|
| `api/` | Axios client configured with HTTP Basic auth session storage and typed endpoint wrappers. |
| `components/` | Reusable UI components (`Navbar`, `StatCard`, `PriorityBadge`, `StatusBadge`, `AnalysisResultsPanel`). |
| `pages/` | Top-level screens (`LoginPage`, `DashboardPage`, `TicketAnalyzerPage`). |
| `types/` | TypeScript interfaces mirroring backend DTOs. |
| `utils/` | Display labels and priority matrix preview helper. |

## Security & Identity Model
- **Stateless HTTP Basic Auth** backed by `UserDetailsService` and `BCryptPasswordEncoder`.
- **No client-supplied user IDs:** Every controller resolves the caller using Spring Security's `Authentication` object via `UserService.getCurrentUser(authentication)`.
- **Ownership enforcement:** `TicketService.getAuthorizedTicketEntity()` checks that the caller is either the assigned agent or an `ADMIN`, returning `403 Forbidden` otherwise.
- **No native browser auth popup:** A custom `AuthenticationEntryPoint` returns clean JSON `401 Unauthorized` responses.

## AI Analysis Flow
1. Agent opens a ticket and optionally edits title, description, service/category, impact, urgency, or error message.
2. Frontend calls `POST /api/tickets/{id}/analyze`.
3. Backend calculates `calculatedPriority` deterministically via `PriorityService`.
4. `LLMService` builds a controlled prompt and calls either the mock analyzer or the configured OpenAI-compatible provider.
5. Backend parses JSON with Jackson, validates required fields, and returns `AnalysisResponse` keeping `suggestedPriority` separate from `calculatedPriority`.
6. Agent clicks **Save Ticket & AI Analysis** (`POST /api/tickets/{id}/save-analysis`) to persist both the updated ticket and the `TicketAnalysis` record.
7. Clicking **Reset Analysis** (`DELETE /api/tickets/{id}/analysis`) clears only the saved analysis while keeping the original ticket intact.
