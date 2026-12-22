# AI Support Ticket Analyzer

A full-stack, enterprise-style **AI Support Ticket Analyzer** built with **Java 21, Spring Boot 3, React + TypeScript, Tailwind CSS, H2 Database**, and a **provider-agnostic LLM integration** with deterministic mock fallback.

Designed both as a complete working implementation and as a clean, reusable reference for technical assessments.

---

## Key Features

- **Screen 1 — Assigned Support Tickets Dashboard:** KPI summary cards (Total Assigned, P1 Critical, High Urgency, In Progress), search, priority/urgency/status filters, and **Open & Analyze** navigation.
- **Screen 2 — AI Support Ticket Analyzer:** Editable ticket fields (title, description, service/category, impact, urgency, error message), live priority matrix preview, **Analyze Ticket**, and **Reset Analysis** (preserves original ticket).
- **Screen 3 — AI Analysis Results:** Category, **AI suggested priority vs deterministic system priority**, confidence percentage bar, ticket summary, probable root causes with likelihood badges, recommended actions, and **Save Ticket & AI Analysis**.
- **Deterministic Priority Matrix:** Implemented in Java (`PriorityService`) with all 16 combinations unit-tested. Never blindly trusts LLM priority suggestions.
- **Provider-Agnostic LLM Service:** Works out of the box using `mock` mode; switch to OpenAI or any OpenAI-compatible endpoint (e.g., Ollama) via environment variables.
- **Stateless HTTP Basic Security:** Authenticated identity resolved from Spring Security (`Authentication`), BCrypt password hashing, ownership enforcement (`403 Forbidden` for unauthorized ticket access), and JSON `401` responses.

---

## Tech Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA, Spring Security, Jakarta Validation, Jackson, H2, Maven, `RestClient` |
| **Frontend** | React 19, TypeScript, Vite 6, Tailwind CSS v4, Axios, Lucide React |
| **Testing** | JUnit 5, Parameterized Tests, Spring Boot Test, MockMvc, Spring Security Test |
| **Tools** | Postman collection included in [`postman/ticket-analyzer-collection.json`](postman/ticket-analyzer-collection.json) |

---

## Quick Start

### 1. Start the Backend (Port 8080)
```bash
cd backend
mvn spring-boot:run
```

### 2. Start the Frontend (Port 5173)
```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` and sign in with:
- **Username:** `alice` · **Password:** `agent123` (7 assigned tickets)
- **Username:** `bob` · **Password:** `agent123` (1 assigned ticket)

---

## Environment Variables

Copy `.env.example` or export variables before starting the backend:

| Variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` | `8080` | Backend port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Allowed frontend origins |
| `LLM_PROVIDER` | `mock` | `mock`, `openai`, or `compatible` |
| `LLM_API_URL` | `https://api.openai.com/v1/chat/completions` | Chat completions URL |
| `LLM_MODEL` | `gpt-4o-mini` | Model name |
| `LLM_API_KEY` | *(empty)* | API key (required for live providers) |
| `LLM_TIMEOUT_SECONDS` | `20` | HTTP client timeout |
| `VITE_API_BASE_URL` | `/api` | Frontend API base URL |

---

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/health` | Public health check |
| `GET` | `/api/auth/me` | Current authenticated user |
| `GET` | `/api/tickets/assigned` | List assigned tickets (supports `search`, `priority`, `urgency`, `status`) |
| `GET` | `/api/tickets/{id}` | Retrieve single ticket (owner/admin only) |
| `POST` | `/api/tickets/{id}/analyze` | Generate AI analysis preview (does not save) |
| `POST` | `/api/tickets/{id}/save-analysis` | Persist ticket updates and AI analysis |
| `GET` | `/api/tickets/{id}/analysis` | Retrieve saved analysis |
| `DELETE` | `/api/tickets/{id}/analysis` | Reset/delete saved analysis without deleting ticket |

---

## Testing

```bash
# Backend (26 unit & integration tests)
cd backend && mvn test

# Frontend (TypeScript strict check + production build)
cd frontend && npm run build
```

---

## Documentation

- [Architecture](docs/architecture.md)
- [Database Design & ER Diagram](docs/database-design.md)
- [REST API Reference](docs/api-reference.md)
- [Priority Matrix](docs/priority-matrix.md)
- [LLM Integration Guide](docs/llm-integration.md)
- [Backend Walkthrough](docs/backend-walkthrough.md)
- [Frontend Walkthrough](docs/frontend-walkthrough.md)
- [4-Hour Assessment Strategy & Cheatsheet](docs/assessment-cheatsheet.md)
- [Troubleshooting Guide](docs/troubleshooting.md)
- [Reference Material Placeholder](reference-material/README.md)

> **Assessment Notice:** Respect your assessment's rules regarding prewritten code and external assistance. Use this repository as a learning and reference guide.
