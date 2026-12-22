package com.ticketanalyzer.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketanalyzer.dto.AnalysisRequest;
import com.ticketanalyzer.dto.AnalysisResponse;
import com.ticketanalyzer.dto.RootCauseResponse;
import com.ticketanalyzer.entity.Ticket;
import com.ticketanalyzer.entity.TicketAnalysis;
import com.ticketanalyzer.entity.User;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.exception.LLMServiceException;
import com.ticketanalyzer.exception.ResourceNotFoundException;
import com.ticketanalyzer.repository.AnalysisRepository;
import com.ticketanalyzer.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AnalysisService {

    private final TicketService ticketService;
    private final PriorityService priorityService;
    private final LLMService llmService;
    private final AnalysisRepository analysisRepository;
    private final TicketRepository ticketRepository;
    private final ObjectMapper objectMapper;

    public AnalysisService(
            TicketService ticketService,
            PriorityService priorityService,
            LLMService llmService,
            AnalysisRepository analysisRepository,
            TicketRepository ticketRepository,
            ObjectMapper objectMapper
    ) {
        this.ticketService = ticketService;
        this.priorityService = priorityService;
        this.llmService = llmService;
        this.analysisRepository = analysisRepository;
        this.ticketRepository = ticketRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Generates an AI analysis preview WITHOUT mutating the saved ticket or analysis record.
     * Priority is ALWAYS calculated deterministically by PriorityService.
     */
    @Transactional(readOnly = true)
    public AnalysisResponse analyzeTicket(Long ticketId, AnalysisRequest request, User currentUser) {
        Ticket ticket = ticketService.getAuthorizedTicketEntity(ticketId, currentUser);
        Priority calculatedPriority = priorityService.calculatePriority(request.impact(), request.urgency());

        LLMService.LLMResult llmResult = llmService.analyzeTicket(request, calculatedPriority);

        return new AnalysisResponse(
                null,
                ticket.getId(),
                llmResult.category(),
                llmResult.suggestedPriority(),
                calculatedPriority,
                llmResult.confidencePercentage(),
                llmResult.summary(),
                llmResult.probableRootCauses(),
                llmResult.recommendedActions(),
                llmResult.providerUsed(),
                llmResult.modelUsed(),
                false,
                currentUser.getUsername(),
                Instant.now()
        );
    }

    /**
     * Saves the AI analysis against the original ticket and updates the ticket's structured fields
     * using the deterministic priority matrix.
     */
    @Transactional
    public AnalysisResponse saveAnalysis(Long ticketId, AnalysisRequest request, User currentUser) {
        Ticket ticket = ticketService.getAuthorizedTicketEntity(ticketId, currentUser);
        Priority calculatedPriority = priorityService.calculatePriority(request.impact(), request.urgency());

        LLMService.LLMResult llmResult = llmService.analyzeTicket(request, calculatedPriority);

        // Update ticket metadata with validated inputs and deterministic priority
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setServiceCategory(request.serviceCategory().trim());
        ticket.setImpact(request.impact());
        ticket.setUrgency(request.urgency());
        ticket.setPriority(calculatedPriority);
        ticket.setErrorMessage(request.errorMessage() == null ? "" : request.errorMessage().trim());
        ticketRepository.save(ticket);

        TicketAnalysis analysis = analysisRepository.findByTicketId(ticket.getId())
                .orElseGet(TicketAnalysis::new);

        analysis.setTicket(ticket);
        analysis.setCategory(llmResult.category());
        analysis.setLlmSuggestedPriority(llmResult.suggestedPriority());
        analysis.setCalculatedPriority(calculatedPriority);
        analysis.setConfidencePercentage(llmResult.confidencePercentage());
        analysis.setSummary(llmResult.summary());
        analysis.setRootCausesJson(writeJson(llmResult.probableRootCauses()));
        analysis.setRecommendedActionsJson(writeJson(llmResult.recommendedActions()));
        analysis.setProviderUsed(llmResult.providerUsed());
        analysis.setModelUsed(llmResult.modelUsed());
        analysis.setAnalyzedBy(currentUser);
        analysis.setAnalyzedAt(Instant.now());

        TicketAnalysis saved = analysisRepository.save(analysis);
        ticket.setAnalysis(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AnalysisResponse getSavedAnalysis(Long ticketId, User currentUser) {
        Ticket ticket = ticketService.getAuthorizedTicketEntity(ticketId, currentUser);
        TicketAnalysis analysis = analysisRepository.findByTicketId(ticket.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No saved analysis found for ticket id: " + ticketId));
        return toResponse(analysis);
    }

    /**
     * Deletes saved analysis without deleting the original ticket.
     */
    @Transactional
    public void resetAnalysis(Long ticketId, User currentUser) {
        Ticket ticket = ticketService.getAuthorizedTicketEntity(ticketId, currentUser);
        ticket.setAnalysis(null);
        analysisRepository.deleteByTicketId(ticket.getId());
    }

    private AnalysisResponse toResponse(TicketAnalysis analysis) {
        List<RootCauseResponse> rootCauses = readJson(
                analysis.getRootCausesJson(),
                new TypeReference<List<RootCauseResponse>>() {}
        );
        List<String> recommendedActions = readJson(
                analysis.getRecommendedActionsJson(),
                new TypeReference<List<String>>() {}
        );
        return new AnalysisResponse(
                analysis.getId(),
                analysis.getTicket().getId(),
                analysis.getCategory(),
                analysis.getLlmSuggestedPriority(),
                analysis.getCalculatedPriority(),
                analysis.getConfidencePercentage(),
                analysis.getSummary(),
                rootCauses,
                recommendedActions,
                analysis.getProviderUsed(),
                analysis.getModelUsed(),
                true,
                analysis.getAnalyzedBy().getUsername(),
                analysis.getAnalyzedAt()
        );
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new LLMServiceException("Failed to serialize analysis payload.", ex);
        }
    }

    private <T> T readJson(String json, TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (Exception ex) {
            throw new LLMServiceException("Failed to read stored analysis payload.", ex);
        }
    }
}
