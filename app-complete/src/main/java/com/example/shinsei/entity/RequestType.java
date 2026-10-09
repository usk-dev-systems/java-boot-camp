package com.example.shinsei.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "request_types")
public class RequestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String name;

    private boolean requiresAmount;

    private boolean requiresPeriod;

    protected RequestType() {
    }

    public RequestType(String code, String name, boolean requiresAmount, boolean requiresPeriod) {
        this.code = code;
        this.name = name;
        this.requiresAmount = requiresAmount;
        this.requiresPeriod = requiresPeriod;
    }

    public void update(String code, String name, boolean requiresAmount, boolean requiresPeriod) {
        this.code = code;
        this.name = name;
        this.requiresAmount = requiresAmount;
        this.requiresPeriod = requiresPeriod;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isRequiresAmount() {
        return requiresAmount;
    }

    public boolean isRequiresPeriod() {
        return requiresPeriod;
    }
}
