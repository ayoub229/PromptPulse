package com.novastack.promptpulse.dto;

public class ModelResponse {

    private Long id;
    private String provider;
    private String modelName;
    private Boolean active;

    public ModelResponse(Long id, String provider,
                         String modelName, Boolean active) {
        this.id = id;
        this.provider = provider;
        this.modelName = modelName;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getProvider() {
        return provider;
    }

    public String getModelName() {
        return modelName;
    }

    public Boolean getActive() {
        return active;
    }
}