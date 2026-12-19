package com.novastack.promptpulse.service;
import com.novastack.promptpulse.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.novastack.promptpulse.model.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import com.novastack.promptpulse.dto.UsageResponse;
import java.util.*;
@Service
public class UsageService {
    private final EngineerRepository engineerRepository;
    private final LlmModelRepository llmModelRepository;
    private final UsageLogRepository usageLogRepository;

    public UsageService(EngineerRepository engineerRepository, LlmModelRepository llmModelRepository, UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.llmModelRepository = llmModelRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public UsageLog recordUsage(
            Long engineerId,
            Long modelId,
            Integer inputTokens,
            Integer outputTokens,
            String purpose) {

        if (engineerId == null || modelId == null
                || inputTokens == null || outputTokens == null
                || inputTokens < 0 || outputTokens < 0
                || purpose == null || purpose.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid usage input");
        }

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Engineer not found"));

        LlmModel model = llmModelRepository.findById(modelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found"));



        if (!Boolean.TRUE.equals(engineer.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Engineer is not active");
        }

        if (!Boolean.TRUE.equals(model.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model is not active");
        }

        UsageLog usageLog = new UsageLog();
        usageLog.setEngineer(engineer);
        usageLog.setModel(model);
        usageLog.setInputTokens(inputTokens);
        usageLog.setOutputTokens(outputTokens);
        usageLog.setPurpose(purpose);
        usageLog.setUsedAt(LocalDateTime.now());
        return usageLogRepository.save(usageLog);




    }

    public List<UsageResponse> getAllUsages() {

        List<UsageLog> usages = usageLogRepository.findAll();

        return usages.stream()
                .map(usage -> new UsageResponse(
                        usage.getId(),
                        usage.getInputTokens(),
                        usage.getOutputTokens(),
                        usage.getPurpose(),
                        usage.getUsedAt(),
                        usage.getEngineer().getId(),
                        usage.getModel().getId()
                ))
                .toList();
    }
}
