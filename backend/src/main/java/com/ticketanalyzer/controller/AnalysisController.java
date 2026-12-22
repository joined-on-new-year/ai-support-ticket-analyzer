package com.ticketanalyzer.controller;

import com.ticketanalyzer.dto.AnalysisRequest;
import com.ticketanalyzer.dto.AnalysisResponse;
import com.ticketanalyzer.entity.User;
import com.ticketanalyzer.service.AnalysisService;
import com.ticketanalyzer.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/{id}")
public class AnalysisController {

    private final AnalysisService analysisService;
    private final UserService userService;

    public AnalysisController(AnalysisService analysisService, UserService userService) {
        this.analysisService = analysisService;
        this.userService = userService;
    }

    @PostMapping("/analyze")
    public AnalysisResponse analyzeTicket(
            @PathVariable Long id,
            @Valid @RequestBody AnalysisRequest request,
            Authentication authentication
    ) {
        User currentUser = userService.getCurrentUser(authentication);
        return analysisService.analyzeTicket(id, request, currentUser);
    }

    @PostMapping("/save-analysis")
    public AnalysisResponse saveAnalysis(
            @PathVariable Long id,
            @Valid @RequestBody AnalysisRequest request,
            Authentication authentication
    ) {
        User currentUser = userService.getCurrentUser(authentication);
        return analysisService.saveAnalysis(id, request, currentUser);
    }

    @GetMapping("/analysis")
    public AnalysisResponse getSavedAnalysis(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User currentUser = userService.getCurrentUser(authentication);
        return analysisService.getSavedAnalysis(id, currentUser);
    }

    @DeleteMapping("/analysis")
    public ResponseEntity<Void> resetAnalysis(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User currentUser = userService.getCurrentUser(authentication);
        analysisService.resetAnalysis(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
