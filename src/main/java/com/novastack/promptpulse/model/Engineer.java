
package com.novastack.promptpulse.model;

import jakarta.persistence.*;

import java.util.*;
@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String team;
    private Integer monthlyTokenLimit;
    private Boolean active;

    @OneToMany(mappedBy = "engineer")
    private List<UsageLog> usageLogs = new ArrayList<>();

    @ManyToMany
    @JoinTable(name="engineer_models" , joinColumns = @JoinColumn(name="engineer_id"), inverseJoinColumns=@JoinColumn(name="model_id"))

    private List<LlmModel> models = new ArrayList<>();
    // Constructeur vide
    public Engineer() {
    }

    // Constructeur avec paramètres
    public Engineer(String fullName, String team,
                    Integer monthlyTokenLimit, Boolean active) {
        this.fullName = fullName;
        this.team = team;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.active = active;
    }

    // Getters et setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public Integer getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }

    public void setMonthlyTokenLimit(Integer monthlyTokenLimit) {
        this.monthlyTokenLimit = monthlyTokenLimit;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
