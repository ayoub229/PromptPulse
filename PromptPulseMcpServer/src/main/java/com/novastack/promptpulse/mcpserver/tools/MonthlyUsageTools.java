package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Component
public class MonthlyUsageTools {
    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository, UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "getMonthlyUsage", description = "Retourne la consommation de tokens du mois courant pour un ingénieur.")
    @Transactional(readOnly = true)
    public MonthlyUsage getMonthlyUsage(
            @McpToolParam(description = "Nom complet de l'ingénieur", required = true) String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Nom requis");
        }
        Engineer engineer = engineerRepository.findByFullNameIgnoreCase(fullName.trim())
                .orElseThrow(() -> new IllegalArgumentException("Ingénieur introuvable"));
        LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
        long consumed = usageLogRepository.sumTokensForPeriod(
                engineer.getId(), firstDay.atStartOfDay(), firstDay.plusMonths(1).atStartOfDay());
        int quota = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(0L, quota - consumed);
        String status = consumed >= quota ? "Quota reached"
                : consumed * 100.0 >= quota * 80.0 ? "Near limit" : "Normal";
        return new MonthlyUsage(engineer.getFullName(), consumed, quota, remaining, status);
    }

    public record MonthlyUsage(String engineerName, long consumedTokens, int quota,
                               long remainingTokens, String status) {
    }
}
