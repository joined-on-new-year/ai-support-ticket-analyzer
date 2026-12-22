# LLM Integration Guide

The LLM layer is isolated inside [`LLMService.java`](file:///home/antigravity/ai-support-ticket-analyzer/backend/src/main/java/com/ticketanalyzer/service/LLMService.java) and configured via [`LLMProperties.java`](file:///home/antigravity/ai-support-ticket-analyzer/backend/src/main/java/com/ticketanalyzer/config/LLMProperties.java).

## Configuration (Environment Variables)

| Variable | Default | Description |
|---|---|---|
| `LLM_PROVIDER` | `mock` | `mock`, `openai`, or `compatible` (any OpenAI-compatible Chat Completions endpoint). |
| `LLM_API_URL` | `https://api.openai.com/v1/chat/completions` | Target endpoint URL. |
| `LLM_MODEL` | `gpt-4o-mini` | Model identifier sent in the request payload. |
| `LLM_API_KEY` | *(empty)* | Secret bearer token. Never hardcoded or committed. |
| `LLM_TIMEOUT_SECONDS` | `20` | Connect and read timeout applied to Java `HttpClient` / `RestClient`. |

## Switching to a Live Provider

```bash
export LLM_PROVIDER=openai
export LLM_API_URL=https://api.openai.com/v1/chat/completions
export LLM_MODEL=gpt-4o-mini
export LLM_API_KEY="sk-your-key-here"
cd backend && mvn spring-boot:run
```

For local Ollama (OpenAI-compatible endpoint):

```bash
export LLM_PROVIDER=compatible
export LLM_API_URL=http://localhost:11434/v1/chat/completions
export LLM_MODEL=llama3.1
export LLM_API_KEY=ollama
```

## Prompt & JSON Validation Contract
`LLMService` instructs the model to return **only** a strict JSON object with:
- `category` (non-blank string)
- `suggestedPriority` (`P1` | `P2` | `P3` | `P4`)
- `confidencePercentage` (integer `0..100`)
- `summary` (non-blank string)
- `probableRootCauses` (non-empty array of `{ cause, likelihood, explanation }`)
- `recommendedActions` (non-empty array of non-blank strings)

Before parsing, optional markdown code fences (` ```json ... ``` `) are stripped. Missing fields, invalid priority values, out-of-range confidence scores, timeouts, or network errors raise `LLMServiceException`, which `GlobalExceptionHandler` translates into `502 Bad Gateway` with a clean message (never exposing API keys).

## Mock Fallback Provider
When `LLM_PROVIDER=mock`, `LLMService` returns realistic, ticket-aware mock analyses (for SSO/OAuth, Payment Timeouts, Database Pool Exhaustion, Email Queue Backlogs, and generic incidents) so the full application works out of the box without any API key or external network call.
