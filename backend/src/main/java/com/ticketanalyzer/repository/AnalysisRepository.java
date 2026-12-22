package com.ticketanalyzer.repository;

import com.ticketanalyzer.entity.TicketAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnalysisRepository extends JpaRepository<TicketAnalysis, Long> {
    Optional<TicketAnalysis> findByTicketId(Long ticketId);
    void deleteByTicketId(Long ticketId);
}
