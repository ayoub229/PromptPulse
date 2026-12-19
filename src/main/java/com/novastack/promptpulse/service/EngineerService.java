
package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.novastack.promptpulse.repository.UsageLogRepository;
import com.novastack.promptpulse.dto.QuotaResponse;

import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public EngineerService(EngineerRepository engineerRepository , UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository=usageLogRepository;
    }

    public List<EngineerResponse> getAllEngineers() {

        List<Engineer> engineers = engineerRepository.findAll();

        return engineers.stream()
                .map(engineer -> new EngineerResponse(
                        engineer.getId(),
                        engineer.getFullName(),
                        engineer.getTeam(),
                        engineer.getMonthlyTokenLimit(),
                        engineer.getActive()
                ))
                .toList();
    }

    public QuotaResponse getQuota(Long engineerId) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Engineer not found"));

        Long consumedTokens =
                usageLogRepository.getCurrentMonthTotalTokens(engineerId);

        Integer monthlyLimit = engineer.getMonthlyTokenLimit();

        Long remainingTokens = Math.max(
                0L,
                monthlyLimit.longValue() - consumedTokens
        );

        Double usagePercentage = (consumedTokens * 100.0) / monthlyLimit;

        String status;

        if (usagePercentage >= 100) {
            status = "Quota reached";
        } else if (usagePercentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(
                engineer.getId(),
                engineer.getFullName(),
                consumedTokens,
                monthlyLimit,
                remainingTokens,
                usagePercentage,
                status
        );
    }
}
