
package com.novastack.promptpulse.model;

import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "llm_models")
public class LlmModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String provider;

    private String modelName;

    private Boolean active;
    @OneToMany(mappedBy = "model")
    private List<UsageLog> usageLogs = new ArrayList<>();

    @ManyToMany(mappedBy = "models")
    private List<Engineer> engineers = new ArrayList<>();

    public LlmModel() {

    }

    public LlmModel( String provider, String modelName, Boolean active) {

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

    public void setId(Long id) {
        this.id = id;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }



}
