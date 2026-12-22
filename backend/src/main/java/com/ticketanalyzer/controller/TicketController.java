package com.ticketanalyzer.controller;

import com.ticketanalyzer.dto.TicketResponse;
import com.ticketanalyzer.entity.User;
import com.ticketanalyzer.enums.Priority;
import com.ticketanalyzer.enums.TicketStatus;
import com.ticketanalyzer.enums.Urgency;
import com.ticketanalyzer.service.TicketService;
import com.ticketanalyzer.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final UserService userService;

    public TicketController(TicketService ticketService, UserService userService) {
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @GetMapping("/assigned")
    public List<TicketResponse> getAssignedTickets(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Urgency urgency,
            @RequestParam(required = false) TicketStatus status
    ) {
        User currentUser = userService.getCurrentUser(authentication);
        return ticketService.getAssignedTickets(currentUser, search, priority, urgency, status);
    }

    @GetMapping("/{id}")
    public TicketResponse getTicketById(@PathVariable Long id, Authentication authentication) {
        User currentUser = userService.getCurrentUser(authentication);
        return ticketService.getTicketById(id, currentUser);
    }
}
