package com.ticketanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketanalyzer.config.LLMProperties;
import com.ticketanalyzer.dto.AnalysisRequest;
import com.ticketanalyzer.dto.RootCauseResponse;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.exception.LLMServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class LLMService {

    private static final Logger log = LoggerFactory.getLogger(LLMService.class);

    private final LLMProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public record LLMResult(
            String category,
            Priority suggestedPriority,
            int confidencePercentage,
            String summary,
            List<RootCauseResponse> probableRootCauses,
            List<String> recommendedActions,
            String providerUsed,
            String modelUsed
    ) {
    }

    public LLMService(LLMProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = buildRestClient(properties.getTimeoutSeconds());
    }

    private RestClient buildRestClient(int timeoutSeconds) {
        Duration timeout = Duration.ofSeconds(Math.max(timeoutSeconds, 5));
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);
        return RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public LLMResult analyzeTicket(AnalysisRequest request, Priority deterministicPriority) {
        String provider = normalizeProvider(properties.getProvider());

        if ("mock".equals(provider)) {
            return buildMockAnalysis(request, deterministicPriority);
        }

        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new LLMServiceException("LLM API key is not configured. Set LLM_API_KEY or switch LLM_PROVIDER=mock.");
        }

        String rawContent = callOpenAICompatibleProvider(request);
        return parseAndValidateResponse(rawContent, provider, properties.getModel());
    }

    private String normalizeProvider(String provider) {
        if (provider == null || provider.isBlank()) {
            return "mock";
        }
        return provider.trim().toLowerCase(Locale.ROOT);
    }

    private String callOpenAICompatibleProvider(AnalysisRequest request) {
        String systemPrompt = """
                You are an enterprise IT support incident analyst.
                Respond ONLY with a valid JSON object matching this exact schema (no markdown, no extra text):
                {
                  "category": "string",
                  "suggestedPriority": "P1" | "P2" | "P3" | "P4",
                  "confidencePercentage": 0-100 integer,
                  "summary": "concise summary string",
                  "probableRootCauses": [
                    {
                      "cause": "short cause title",
                      "likelihood": "High" | "Medium" | "Low",
                      "explanation": "brief technical rationale"
                    }
                  ],
                  "recommendedActions": [
                    "concrete troubleshooting or remediation step"
                  ]
                }
                """;

        String userPrompt = buildUserPrompt(request);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", properties.getModel());
        payload.put("temperature", 0.2);
        payload.put("response_format", Map.of("type", "json_object"));
        payload.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        ));

        try {
            String responseBody = restClient.post()
                    .uri(properties.getApiUrl())
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) {
                throw new LLMServiceException("LLM provider returned an empty response.");
            }

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (contentNode.isMissingNode() || contentNode.asText().isBlank()) {
                throw new LLMServiceException("LLM response did not contain choices[0].message.content.");
            }
            return contentNode.asText();
        } catch (RestClientException ex) {
            log.warn("LLM provider request failed: {}", ex.getMessage());
            throw new LLMServiceException("Failed to reach configured LLM provider. Check endpoint, credentials, or timeout.", ex);
        } catch (LLMServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new LLMServiceException("Failed to read response from LLM provider.", ex);
        }
    }

    String buildUserPrompt(AnalysisRequest request) {
        return """
                Analyze the following IT support ticket and return structured JSON:
                Title: %s
                Service/Category: %s
                Impact: %s
                Urgency: %s
                Description: %s
                Error Message: %s
                """.formatted(
                request.title(),
                request.serviceCategory(),
                request.impact().getLabel(),
                request.urgency().getLabel(),
                request.description(),
                request.errorMessage() == null || request.errorMessage().isBlank() ? "N/A" : request.errorMessage()
        );
    }

    public LLMResult parseAndValidateResponse(String rawContent, String providerUsed, String modelUsed) {
        String cleanedJson = stripMarkdownCodeFences(rawContent);
        try {
            JsonNode node = objectMapper.readTree(cleanedJson);

            String category = requireNonBlankText(node, "category");
            String suggestedPriorityText = requireNonBlankText(node, "suggestedPriority").toUpperCase(Locale.ROOT);
            Priority suggestedPriority;
            try {
                suggestedPriority = Priority.valueOf(suggestedPriorityText);
            } catch (IllegalArgumentException ex) {
                throw new LLMServiceException("Invalid suggestedPriority returned by LLM: " + suggestedPriorityText);
            }

            if (!node.has("confidencePercentage") || !node.get("confidencePercentage").isNumber()) {
                throw new LLMServiceException("LLM response is missing numeric field: confidencePercentage");
            }
            int confidence = node.get("confidencePercentage").asInt();
            if (confidence < 0 || confidence > 100) {
                throw new LLMServiceException("LLM confidencePercentage must be between 0 and 100.");
            }

            String summary = requireNonBlankText(node, "summary");

            JsonNode rootCausesNode = node.get("probableRootCauses");
            if (rootCausesNode == null || !rootCausesNode.isArray() || rootCausesNode.isEmpty()) {
                throw new LLMServiceException("LLM response must include at least one probableRootCause.");
            }
            List<RootCauseResponse> rootCauses = new ArrayList<>();
            for (JsonNode causeNode : rootCausesNode) {
                String cause = requireNonBlankText(causeNode, "cause");
                String likelihood = requireNonBlankText(causeNode, "likelihood");
                String explanation = causeNode.path("explanation").asText("");
                rootCauses.add(new RootCauseResponse(cause, likelihood, explanation));
            }

            JsonNode actionsNode = node.get("recommendedActions");
            if (actionsNode == null || !actionsNode.isArray() || actionsNode.isEmpty()) {
                throw new LLMServiceException("LLM response must include at least one recommendedAction.");
            }
            List<String> actions = new ArrayList<>();
            for (JsonNode actionNode : actionsNode) {
                String action = actionNode.asText("").trim();
                if (!action.isEmpty()) {
                    actions.add(action);
                }
            }
            if (actions.isEmpty()) {
                throw new LLMServiceException("LLM response recommendedActions cannot be blank.");
            }

            return new LLMResult(
                    category,
                    suggestedPriority,
                    confidence,
                    summary,
                    rootCauses,
                    actions,
                    providerUsed,
                    modelUsed == null || modelUsed.isBlank() ? "unknown" : modelUsed
            );
        } catch (LLMServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new LLMServiceException("LLM returned invalid JSON that could not be parsed.", ex);
        }
    }

    private String requireNonBlankText(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || field.isNull() || field.asText().trim().isEmpty()) {
            throw new LLMServiceException("LLM response is missing required field: " + fieldName);
        }
        return field.asText().trim();
    }

    private String stripMarkdownCodeFences(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }

    private LLMResult buildMockAnalysis(AnalysisRequest request, Priority deterministicPriority) {
        String combined = (request.title() + " " + request.serviceCategory() + " " +
                (request.errorMessage() == null ? "" : request.errorMessage())).toLowerCase(Locale.ROOT);

        List<RootCauseResponse> rootCauses;
        List<String> actions;
        int confidence;
        String summary;

        if (combined.contains("sso") || combined.contains("oauth") || combined.contains("auth") || combined.contains("jwk")) {
            confidence = 91;
            summary = "Token signature verification is failing during SSO login, likely triggered by a mismatched or unrefreshed signing key after certificate rotation.";
            rootCauses = List.of(
                    new RootCauseResponse("Stale JWK / signing certificate cache", "High", "Identity callback reports invalid_signature for a newly rotated key ID."),
                    new RootCauseResponse("Identity provider metadata drift", "Medium", "Service provider may still reference the old public key endpoint or issuer URL."),
                    new RootCauseResponse("System clock skew on auth nodes", "Low", "Skew exceeding allowed tolerance can cause token validation failures.")
            );
            actions = List.of(
                    "Refresh the JWK set cache across all authentication service instances and verify the active kid matches the IdP.",
                    "Rollback or dual-publish the previous signing key temporarily if enterprise logins remain blocked.",
                    "Validate NTP synchronization and inspect OAuth callback logs for remaining signature errors.",
                    "Notify the IAM team and add an automated alert for upcoming certificate rotations."
            );
        } else if (combined.contains("payment") || combined.contains("timeout") || combined.contains("504")) {
            confidence = 87;
            summary = "Outbound payment gateway requests are exceeding the 15-second read timeout during peak load, leaving transactions in a pending state.";
            rootCauses = List.of(
                    new RootCauseResponse("Upstream payment provider latency spike", "High", "Read timeout originates while waiting for the external charge endpoint."),
                    new RootCauseResponse("Connection pool or thread saturation", "Medium", "Queued retry requests can amplify latency during high traffic."),
                    new RootCauseResponse("Aggressive timeout or missing circuit breaker", "Low", "Lack of backoff/idempotency handling keeps orders stuck in PENDING.")
            );
            actions = List.of(
                    "Check payment provider status page and inspect p95/p99 latency metrics for /v2/charge.",
                    "Verify idempotency keys before retrying stuck PENDING transactions to prevent duplicate charges.",
                    "Enable exponential backoff with a circuit breaker to protect checkout threads.",
                    "Coordinate with Finance to reconcile pending orders once the gateway stabilizes."
            );
        } else if (combined.contains("hikari") || combined.contains("database") || combined.contains("pool") || combined.contains("oracle")) {
            confidence = 89;
            summary = "The reporting database connection pool is fully saturated, preventing scheduled BI jobs and dashboards from acquiring connections.";
            rootCauses = List.of(
                    new RootCauseResponse("Long-running or unindexed reporting queries", "High", "Active connections remain occupied at max pool size (20/20)."),
                    new RootCauseResponse("Unclosed JDBC connection leak", "Medium", "Exceptions or missing try-with-resources blocks can pin connections indefinitely."),
                    new RootCauseResponse("Concurrent batch job spike", "Low", "Overlapping BI schedules exhaust the shared pool capacity.")
            );
            actions = List.of(
                    "Inspect active database sessions and identify queries running longer than normal thresholds.",
                    "Enable HikariCP leak detection logging temporarily in staging/production.",
                    "Stagger heavy BI report schedules and route read-only workloads to a replica if available.",
                    "Review connection pool sizing against database max session limits before increasing maximum-pool-size."
            );
        } else if (combined.contains("queue") || combined.contains("rabbitmq") || combined.contains("email")) {
            confidence = 86;
            summary = "The email notification queue has accumulated a significant backlog, delaying password resets and transactional alerts across the enterprise.";
            rootCauses = List.of(
                    new RootCauseResponse("Notification consumer crash or slow SMTP relay", "High", "Queue depth of 14,820 indicates production rate is exceeding consumption."),
                    new RootCauseResponse("Poison message retry loop", "Medium", "Repeatedly failing messages can block worker throughput."),
                    new RootCauseResponse("Downstream SMTP throttling", "Low", "Rate limits from the email provider reduce effective send concurrency.")
            );
            actions = List.of(
                    "Verify consumer pod health, CPU/memory metrics, and SMTP relay response codes.",
                    "Temporarily scale up notification worker replicas to drain the backlog.",
                    "Move poison/unparseable messages to a dead-letter queue for isolated investigation.",
                    "Prioritize high-urgency messages (such as password resets) on a dedicated queue."
            );
        } else {
            confidence = 78;
            summary = "Support ticket indicates a service disruption in " + request.serviceCategory() + " requiring targeted log inspection, recent change correlation, and service health verification.";
            rootCauses = List.of(
                    new RootCauseResponse("Recent configuration or deployment change", "High", "Issues scoped to a specific service frequently follow config or release updates."),
                    new RootCauseResponse("External dependency or rate-limit constraint", "Medium", "Upstream API throttling or transient network failures may trigger this behavior."),
                    new RootCauseResponse("Client environment or local cache issue", "Low", "Browser, OS version, or local asset resolution issues can reproduce selectively.")
            );
            actions = List.of(
                    "Review recent deployments and configuration changes affecting " + request.serviceCategory() + ".",
                    "Inspect application and gateway logs around the reported error message.",
                    "Reproduce the issue in a controlled test environment and confirm scope of affected users.",
                    "Document workaround steps and escalate to the owning engineering team if unresolved."
            );
        }

        return new LLMResult(
                request.serviceCategory(),
                deterministicPriority,
                confidence,
                summary,
                rootCauses,
                actions,
                "mock",
                "mock-analyzer-v1"
        );
    }
}
