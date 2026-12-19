package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.service.UsageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping
    public List<UsageResponse> getAllUsages() {
        return usageService.getAllUsages();
    }

    @PostMapping
    public ResponseEntity<UsageResponse> createUsage(
            @RequestBody UsageRequest request) {

        UsageLog savedUsage = usageService.recordUsage(
                request.getEngineerId(),
                request.getModelId(),
                request.getInputTokens(),
                request.getOutputTokens(),
                request.getPurpose()
        );

        UsageResponse response = new UsageResponse(
                savedUsage.getId(),
                savedUsage.getInputTokens(),
                savedUsage.getOutputTokens(),
                savedUsage.getPurpose(),
                savedUsage.getUsedAt(),
                savedUsage.getEngineer().getId(),
                savedUsage.getModel().getId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}