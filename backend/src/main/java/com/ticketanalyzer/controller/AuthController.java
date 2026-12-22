package com.ticketanalyzer.controller;

import com.ticketanalyzer.dto.UserSummaryResponse;
import com.ticketanalyzer.entity.User;
import com.ticketanalyzer.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserSummaryResponse me(Authentication authentication) {
        User currentUser = userService.getCurrentUser(authentication);
        return userService.toSummary(currentUser);
    }
}
