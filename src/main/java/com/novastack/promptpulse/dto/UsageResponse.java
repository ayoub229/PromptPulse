package com.novastack.promptpulse.dto;
import java.time.LocalDateTime;
public class UsageResponse {

    private Long id;
    private Integer inputTokens;
    private Integer outputTokens;
    private String purpose;
    private LocalDateTime usedAt;
    private Long engineerId;
    private Long modelId;

    public UsageResponse(
            Long id,
            Integer inputTokens,
            Integer outputTokens,
            String purpose,
            LocalDateTime usedAt,
            Long engineerId,
            Long modelId) {

        this.id = id;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.purpose = purpose;
        this.usedAt = usedAt;
        this.engineerId = engineerId;
        this.modelId = modelId;
    }

    public Long getEngineerId() {
        return engineerId;
    }

    public Long getId() {
        return id;
    }

    public Integer getInputTokens() {
        return inputTokens;
    }

    public Long getModelId() {
        return modelId;
    }

    public Integer getOutputTokens() {
        return outputTokens;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }
}