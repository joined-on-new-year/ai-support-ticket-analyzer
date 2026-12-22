package com.ticketanalyzer.entity;

import com.ticketanalyzer.enums.Priority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "ticket_analyses")
public class TicketAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false, unique = true)
    private Ticket ticket;

    @Column(nullable = false, length = 120)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority llmSuggestedPriority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority calculatedPriority;

    @Column(nullable = false)
    private Integer confidencePercentage;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String rootCausesJson;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String recommendedActionsJson;

    @Column(nullable = false, length = 40)
    private String providerUsed;

    @Column(nullable = false, length = 80)
    private String modelUsed;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analyzed_by_id", nullable = false)
    private User analyzedBy;

    @Column(nullable = false)
    private Instant analyzedAt;

    public TicketAnalysis() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Priority getLlmSuggestedPriority() {
        return llmSuggestedPriority;
    }

    public void setLlmSuggestedPriority(Priority llmSuggestedPriority) {
        this.llmSuggestedPriority = llmSuggestedPriority;
    }

    public Priority getCalculatedPriority() {
        return calculatedPriority;
    }

    public void setCalculatedPriority(Priority calculatedPriority) {
        this.calculatedPriority = calculatedPriority;
    }

    public Integer getConfidencePercentage() {
        return confidencePercentage;
    }

    public void setConfidencePercentage(Integer confidencePercentage) {
        this.confidencePercentage = confidencePercentage;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getRootCausesJson() {
        return rootCausesJson;
    }

    public void setRootCausesJson(String rootCausesJson) {
        this.rootCausesJson = rootCausesJson;
    }

    public String getRecommendedActionsJson() {
        return recommendedActionsJson;
    }

    public void setRecommendedActionsJson(String recommendedActionsJson) {
        this.recommendedActionsJson = recommendedActionsJson;
    }

    public String getProviderUsed() {
        return providerUsed;
    }

    public void setProviderUsed(String providerUsed) {
        this.providerUsed = providerUsed;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    public void setModelUsed(String modelUsed) {
        this.modelUsed = modelUsed;
    }

    public User getAnalyzedBy() {
        return analyzedBy;
    }

    public void setAnalyzedBy(User analyzedBy) {
        this.analyzedBy = analyzedBy;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(Instant analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}
