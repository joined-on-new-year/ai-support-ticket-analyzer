package com.ticketanalyzer.config;

import com.ticketanalyzer.entity.Ticket;
import com.ticketanalyzer.entity.User;
import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Role;
import com.ticketanalyzer.enums.TicketStatus;
import com.ticketanalyzer.enums.Urgency;
import com.ticketanalyzer.repository.TicketRepository;
import com.ticketanalyzer.repository.UserRepository;
import com.ticketanalyzer.service.PriorityService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final PriorityService priorityService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            TicketRepository ticketRepository,
            PriorityService priorityService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.priorityService = priorityService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User alice = userRepository.save(new User(
                "alice",
                "alice@enterprise.local",
                "Alice Sharma",
                passwordEncoder.encode("agent123"),
                Role.AGENT
        ));

        User bob = userRepository.save(new User(
                "bob",
                "bob@enterprise.local",
                "Bob Patel",
                passwordEncoder.encode("agent123"),
                Role.AGENT
        ));

        List<Ticket> seedTickets = List.of(
                createTicket(
                        "INC-1001",
                        "Production SSO Login Returning HTTP 500",
                        "Users across all regions cannot sign in via corporate SSO since 08:15 UTC. The identity provider callback fails during token validation after last night's certificate rotation.",
                        "Authentication & Identity",
                        Impact.ENTERPRISE_WIDE,
                        Urgency.CRITICAL,
                        TicketStatus.IN_PROGRESS,
                        "org.springframework.security.oauth2.core.OAuth2AuthenticationException: invalid_signature on JWK kid=prod-2026-12",
                        alice
                ),
                createTicket(
                        "INC-1002",
                        "Payment Gateway Checkout Timeouts",
                        "Finance and customer support report frequent 504 gateway timeouts when processing credit card payments during peak hours. Orders remain stuck in PENDING state.",
                        "Payments",
                        Impact.DEPARTMENT,
                        Urgency.HIGH,
                        TicketStatus.IN_PROGRESS,
                        "java.net.SocketTimeoutException: Read timed out calling https://payments.internal/v2/charge after 15000ms",
                        alice
                ),
                createTicket(
                        "INC-1003",
                        "Oracle Reporting Database Connection Pool Exhausted",
                        "Scheduled BI reports and the analytics dashboard are failing to load for multiple teams. HikariCP logs show active connections pinned at maximum pool size.",
                        "Database",
                        Impact.MULTIPLE_USERS,
                        Urgency.HIGH,
                        TicketStatus.OPEN,
                        "HikariPool-1 - Connection is not available, request timed out after 30001ms (total=20, active=20, idle=0)",
                        alice
                ),
                createTicket(
                        "INC-1004",
                        "VPN Disconnects Every 20 Minutes on macOS",
                        "A single remote engineer experiences recurring VPN tunnel drops on macOS 15.2 while working over home Wi-Fi. Other team members are unaffected.",
                        "Network & VPN",
                        Impact.INDIVIDUAL_USER,
                        Urgency.MEDIUM,
                        TicketStatus.OPEN,
                        "IKEv2 SA rekey failed: peer did not respond within timeout window",
                        alice
                ),
                createTicket(
                        "INC-1005",
                        "Export to PDF Missing Header Logo",
                        "One account manager noticed the company logo is missing from exported PDF invoices after switching browser zoom to 125%.",
                        "Reporting",
                        Impact.INDIVIDUAL_USER,
                        Urgency.LOW,
                        TicketStatus.OPEN,
                        "AssetLoader warning: relative path /assets/logo.svg could not be resolved in headless renderer",
                        alice
                ),
                createTicket(
                        "INC-1006",
                        "Email Notification Queue Backlog",
                        "Transactional emails including password resets and approval alerts are delayed by 45 minutes across the enterprise.",
                        "Messaging & Email",
                        Impact.ENTERPRISE_WIDE,
                        Urgency.HIGH,
                        TicketStatus.IN_PROGRESS,
                        "RabbitMQ consumer lag exceeded threshold: queue=notifications.email depth=14820",
                        alice
                ),
                createTicket(
                        "INC-1007",
                        "CRM Lead Sync Returning 429 Rate Limit",
                        "Sales department reports hourly CRM lead sync stopped updating after marketing imported 12,000 new contacts.",
                        "Integrations",
                        Impact.DEPARTMENT,
                        Urgency.MEDIUM,
                        TicketStatus.OPEN,
                        "HTTP 429 Too Many Requests: X-RateLimit-Remaining=0, Retry-After=3600",
                        alice
                ),
                createTicket(
                        "INC-1008",
                        "Laptop Dock External Monitor Flickering",
                        "Bob's assigned ticket: secondary 4K monitor flickers when connected via USB-C hub.",
                        "Hardware",
                        Impact.INDIVIDUAL_USER,
                        Urgency.LOW,
                        TicketStatus.OPEN,
                        "DisplayPort link training warning",
                        bob
                )
        );

        ticketRepository.saveAll(seedTickets);
    }

    private Ticket createTicket(
            String key,
            String title,
            String description,
            String serviceCategory,
            Impact impact,
            Urgency urgency,
            TicketStatus status,
            String errorMessage,
            User assignedTo
    ) {
        Ticket ticket = new Ticket();
        ticket.setTicketKey(key);
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setServiceCategory(serviceCategory);
        ticket.setImpact(impact);
        ticket.setUrgency(urgency);
        ticket.setPriority(priorityService.calculatePriority(impact, urgency));
        ticket.setStatus(status);
        ticket.setErrorMessage(errorMessage);
        ticket.setAssignedTo(assignedTo);
        return ticket;
    }
}
