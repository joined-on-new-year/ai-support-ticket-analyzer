# Mandatory Priority Matrix

Priority calculation is a **deterministic Java business rule** implemented in [`PriorityService.java`](file:///home/antigravity/ai-support-ticket-analyzer/backend/src/main/java/com/ticketanalyzer/service/PriorityService.java).

## Matrix Table

| Impact \ Urgency | Low | Medium | High | Critical |
|---|---|---|---|---|
| **Individual user** | P4 | P3 | P2 | P1 |
| **Multiple users** | P3 | P3 | P2 | P1 |
| **Department** | P3 | P2 | P1 | P1 |
| **Enterprise-wide** | P2 | P1 | P1 | P1 |

## Rules & Safeguards
1. **Never trust the LLM for final priority.** The LLM returns `suggestedPriority`, which is stored and displayed **separately** from `calculatedPriority`.
2. **Backend is authoritative.** Even though the React UI shows a live preview badge when the user changes Impact or Urgency dropdowns, the final persisted priority is always recomputed on the backend.
3. **Null safety.** Passing `null` for either `Impact` or `Urgency` throws `IllegalArgumentException`, mapped to `400 Bad Request` by `GlobalExceptionHandler`.
4. **Full test coverage.** All 16 matrix cells plus null-input checks are verified in `PriorityServiceTest` using JUnit 5 `@ParameterizedTest`.
