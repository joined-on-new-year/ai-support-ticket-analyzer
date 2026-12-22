# REST API Reference

Base URL: `http://localhost:8080/api`

All endpoints except `/api/health` require **HTTP Basic Authentication**.
- Seed agent 1: `alice` / `agent123` (7 assigned tickets)
- Seed agent 2: `bob` / `agent123` (1 assigned ticket)

---

## 1. Health Check
- **Method & Path:** `GET /api/health`
- **Auth:** Public
- **Response (`200 OK`):**
```json
{
  "status": "UP",
  "service": "ai-support-ticket-analyzer"
}
```

## 2. Current Authenticated User
- **Method & Path:** `GET /api/auth/me`
- **Response (`200 OK`):**
```json
{
  "id": 1,
  "username": "alice",
  "fullName": "Alice Sharma",
  "email": "alice@enterprise.local",
  "role": "AGENT"
}
```

## 3. Get Assigned Tickets
- **Method & Path:** `GET /api/tickets/assigned`
- **Optional Query Params:**
  - `search` — case-insensitive match on key, title, description, or category
  - `priority` — `P1`, `P2`, `P3`, `P4`
  - `urgency` — `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
  - `status` — `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`
- **Response (`200 OK`):** Array of `TicketResponse` objects.

## 4. Get Single Ticket
- **Method & Path:** `GET /api/tickets/{id}`
- **Authorization:** Only the assigned agent (or `ADMIN`) may access the ticket. Returns `403 Forbidden` otherwise.
- **Response (`200 OK`):**
```json
{
  "id": 1,
  "ticketKey": "INC-1001",
  "title": "Production SSO Login Returning HTTP 500",
  "description": "Users across all regions cannot sign in via corporate SSO...",
  "serviceCategory": "Authentication & Identity",
  "impact": "ENTERPRISE_WIDE",
  "urgency": "CRITICAL",
  "priority": "P1",
  "status": "IN_PROGRESS",
  "errorMessage": "OAuth2AuthenticationException: invalid_signature on JWK kid=prod-2026-12",
  "assignedToUsername": "alice",
  "assignedToFullName": "Alice Sharma",
  "hasSavedAnalysis": false,
  "createdAt": "2026-12-22T08:20:00Z",
  "updatedAt": "2026-12-22T08:20:00Z"
}
```

## 5. Analyze Ticket (Preview — Not Saved)
- **Method & Path:** `POST /api/tickets/{id}/analyze`
- **Request Body (`AnalysisRequest`):**
```json
{
  "title": "Production SSO Login Returning HTTP 500",
  "description": "Users across all regions cannot sign in via corporate SSO.",
  "serviceCategory": "Authentication & Identity",
  "impact": "ENTERPRISE_WIDE",
  "urgency": "CRITICAL",
  "errorMessage": "invalid_signature on JWK kid=prod-2026-12"
}
```
- **Validation:** `title` (required, ≤200), `description` (required, ≤5000), `serviceCategory` (required, ≤100), `impact` (required enum), `urgency` (required enum), `errorMessage` (optional, ≤3000).
- **Response (`200 OK`):**
```json
{
  "id": null,
  "ticketId": 1,
  "category": "Authentication & Identity",
  "suggestedPriority": "P1",
  "calculatedPriority": "P1",
  "confidencePercentage": 91,
  "summary": "Token signature verification is failing during SSO login...",
  "probableRootCauses": [
    {
      "cause": "Stale JWK / signing certificate cache",
      "likelihood": "High",
      "explanation": "Identity callback reports invalid_signature for a newly rotated key ID."
    }
  ],
  "recommendedActions": [
    "Refresh the JWK set cache across all authentication service instances..."
  ],
  "providerUsed": "mock",
  "modelUsed": "mock-analyzer-v1",
  "saved": false,
  "analyzedBy": "alice",
  "analyzedAt": "2026-12-22T08:25:00Z"
}
```

## 6. Save Ticket & AI Analysis
- **Method & Path:** `POST /api/tickets/{id}/save-analysis`
- **Request Body:** Same validated `AnalysisRequest` JSON as `/analyze`.
- **Behavior:** Recomputes deterministic `calculatedPriority`, updates the ticket fields, persists `TicketAnalysis`, and returns `AnalysisResponse` with `"saved": true`.

## 7. Get Saved Analysis
- **Method & Path:** `GET /api/tickets/{id}/analysis`
- **Response (`200 OK`):** Persisted `AnalysisResponse` (`"saved": true`).
- **Response (`404 Not Found`):** If no analysis has been saved yet for that ticket.

## 8. Reset Saved Analysis
- **Method & Path:** `DELETE /api/tickets/{id}/analysis`
- **Behavior:** Deletes only the saved `TicketAnalysis` record. The original `Ticket` remains intact.
- **Response (`204 No Content`)**

## Standard Error Format
```json
{
  "timestamp": "2026-12-22T08:25:00Z",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request fields",
  "details": {
    "title": "Title is required"
  }
}
```

| Status | Cause |
|---|---|
| `400 Bad Request` | Validation failure or illegal enum/argument value |
| `401 Unauthorized` | Missing or invalid HTTP Basic credentials |
| `403 Forbidden` | Authenticated agent trying to access another agent's ticket |
| `404 Not Found` | Ticket or saved analysis does not exist |
| `502 Bad Gateway` | External LLM timeout, HTTP failure, or invalid JSON output |
