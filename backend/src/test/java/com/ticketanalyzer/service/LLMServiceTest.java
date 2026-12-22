package com.ticketanalyzer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketanalyzer.config.LLMProperties;
import com.ticketanalyzer.dto.AnalysisRequest;
import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.enums.Urgency;
import com.ticketanalyzer.exception.LLMServiceException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LLMServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private LLMService createMockService() {
        LLMProperties props = new LLMProperties();
        props.setProvider("mock");
        return new LLMService(props, objectMapper);
    }

    @Test
    void mockProviderReturnsStructuredResult() {
        LLMService service = createMockService();
        AnalysisRequest req = new AnalysisRequest(
                "Production SSO Login Error",
                "Users cannot sign in",
                "Authentication",
                Impact.ENTERPRISE_WIDE,
                Urgency.CRITICAL,
                "invalid_signature on JWK"
        );

        LLMService.LLMResult result = service.analyzeTicket(req, Priority.P1);
        assertEquals("mock", result.providerUsed());
        assertEquals(Priority.P1, result.suggestedPriority());
        assertFalse(result.probableRootCauses().isEmpty());
        assertFalse(result.recommendedActions().isEmpty());
    }

    @Test
    void parsesValidMarkdownFencedJson() {
        LLMService service = createMockService();
        String fenced = """
                ```json
                {
                  "category": "Database",
                  "suggestedPriority": "P2",
                  "confidencePercentage": 88,
                  "summary": "Connection pool exhausted.",
                  "probableRootCauses": [
                    { "cause": "Slow queries", "likelihood": "High", "explanation": "Unindexed join" }
                  ],
                  "recommendedActions": ["Add index"]
                }
                ```
                """;

        LLMService.LLMResult result = service.parseAndValidateResponse(fenced, "openai", "gpt-4o-mini");
        assertEquals("Database", result.category());
        assertEquals(Priority.P2, result.suggestedPriority());
        assertEquals(88, result.confidencePercentage());
        assertEquals(1, result.probableRootCauses().size());
    }

    @Test
    void rejectsInvalidPriorityOrMissingFields() {
        LLMService service = createMockService();
        String badPriority = """
                {
                  "category": "Database",
                  "suggestedPriority": "P9",
                  "confidencePercentage": 80,
                  "summary": "Test",
                  "probableRootCauses": [{ "cause": "X", "likelihood": "High" }],
                  "recommendedActions": ["Fix it"]
                }
                """;
        assertThrows(LLMServiceException.class, () -> service.parseAndValidateResponse(badPriority, "openai", "test"));

        String missingSummary = """
                {
                  "category": "Database",
                  "suggestedPriority": "P2",
                  "confidencePercentage": 80,
                  "probableRootCauses": [{ "cause": "X", "likelihood": "High" }],
                  "recommendedActions": ["Fix it"]
                }
                """;
        assertThrows(LLMServiceException.class, () -> service.parseAndValidateResponse(missingSummary, "openai", "test"));
    }

    @Test
    void rejectsOutOfRangeConfidence() {
        LLMService service = createMockService();
        String badConfidence = """
                {
                  "category": "Network",
                  "suggestedPriority": "P3",
                  "confidencePercentage": 150,
                  "summary": "Test",
                  "probableRootCauses": [{ "cause": "X", "likelihood": "Medium" }],
                  "recommendedActions": ["Check router"]
                }
                """;
        assertThrows(LLMServiceException.class, () -> service.parseAndValidateResponse(badConfidence, "openai", "test"));
    }
}
