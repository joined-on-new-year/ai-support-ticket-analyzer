package com.ticketanalyzer.repository;

import com.ticketanalyzer.entity.Ticket;
import com.ticketanalyzer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.analysis WHERE t.assignedTo = :user ORDER BY t.priority ASC, t.createdAt DESC")
    List<Ticket> findByAssignedToWithAnalysis(@Param("user") User user);

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.analysis JOIN FETCH t.assignedTo WHERE t.id = :id")
    Optional<Ticket> findByIdWithDetails(@Param("id") Long id);
}
