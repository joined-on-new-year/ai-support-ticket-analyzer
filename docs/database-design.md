# Database Design

## Engine
- **Development / Testing:** H2 in-memory database (`jdbc:h2:mem:ticketanalyzerdb`)
- **H2 Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:ticketanalyzerdb`, User: `sa`, Password: empty)
- **Schema Management:** Hibernate `ddl-auto: update`

## Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ TICKETS : "assigned to"
    USERS ||--o{ TICKET_ANALYSES : "analyzed by"
    TICKETS ||--o| TICKET_ANALYSES : "has optional"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar full_name
        varchar password
        varchar role
    }

    TICKETS {
        bigint id PK
        varchar ticket_key UK
        varchar title
        text description
        varchar service_category
        varchar impact
        varchar urgency
        varchar priority
        varchar status
        text error_message
        bigint assigned_to_id FK
        timestamp created_at
        timestamp updated_at
    }

    TICKET_ANALYSES {
        bigint id PK
        bigint ticket_id FK, UK
        varchar category
        varchar llm_suggested_priority
        varchar calculated_priority
        int confidence_percentage
        text summary
        text root_causes_json
        text recommended_actions_json
        varchar provider_used
        varchar model_used
        bigint analyzed_by_id FK
        timestamp analyzed_at
    }
```

## Table Notes
- **`users`**: Stores support agents and admins. Passwords are always stored as BCrypt hashes.
- **`tickets`**: Stores core incident information. `priority` is always computed by `PriorityService` from `impact` and `urgency`.
- **`ticket_analyses`**: One-to-one optional relationship with `tickets`.
  - `llm_suggested_priority` and `calculated_priority` are stored in **separate columns** so AI suggestions never silently overwrite deterministic policy.
  - `root_causes_json` and `recommended_actions_json` store structured arrays as JSON `TEXT` columns, keeping the schema simple, readable in H2 Console, and fast to implement during a 4-hour assessment.
  - Deleting a row from `ticket_analyses` (via `DELETE /api/tickets/{id}/analysis`) does **not** delete the parent row in `tickets`.

## Relationships Summary
| Parent | Child | Cardinality | Delete Behavior |
|---|---|---|---|
| `User` | `Ticket` | 1 : N | Ticket references assigned `User`. |
| `Ticket` | `TicketAnalysis` | 1 : 0..1 | `orphanRemoval = true` on `Ticket.analysis`; deleting analysis keeps ticket intact. |
| `User` | `TicketAnalysis` | 1 : N | Records which agent performed the saved analysis. |
