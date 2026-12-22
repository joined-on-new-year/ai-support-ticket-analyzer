package com.ticketanalyzer.service;

import com.ticketanalyzer.dto.TicketResponse;
import com.ticketanalyzer.entity.Ticket;
import com.ticketanalyzer.entity.User;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.enums.Role;
import com.ticketanalyzer.enums.TicketStatus;
import com.ticketanalyzer.enums.Urgency;
import com.ticketanalyzer.exception.ResourceNotFoundException;
import com.ticketanalyzer.repository.TicketRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<TicketResponse> getAssignedTickets(
            User currentUser,
            String search,
            Priority priority,
            Urgency urgency,
            TicketStatus status
    ) {
        List<Ticket> tickets = ticketRepository.findByAssignedToWithAnalysis(currentUser);
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        return tickets.stream()
                .filter(ticket -> priority == null || ticket.getPriority() == priority)
                .filter(ticket -> urgency == null || ticket.getUrgency() == urgency)
                .filter(ticket -> status == null || ticket.getStatus() == status)
                .filter(ticket -> query.isEmpty() || matchesQuery(ticket, query))
                .map(this::toResponse)
                .toList();
    }

    public TicketResponse getTicketById(Long ticketId, User currentUser) {
        Ticket ticket = getAuthorizedTicketEntity(ticketId, currentUser);
        return toResponse(ticket);
    }

    public Ticket getAuthorizedTicketEntity(Long ticketId, User currentUser) {
        Ticket ticket = ticketRepository.findByIdWithDetails(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        boolean isOwner = ticket.getAssignedTo().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to access this ticket.");
        }
        return ticket;
    }

    private boolean matchesQuery(Ticket ticket, String query) {
        return containsIgnoreCase(ticket.getTicketKey(), query)
                || containsIgnoreCase(ticket.getTitle(), query)
                || containsIgnoreCase(ticket.getDescription(), query)
                || containsIgnoreCase(ticket.getServiceCategory(), query);
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketKey(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getServiceCategory(),
                ticket.getImpact(),
                ticket.getUrgency(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getErrorMessage(),
                ticket.getAssignedTo().getUsername(),
                ticket.getAssignedTo().getFullName(),
                ticket.getAnalysis() != null,
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
