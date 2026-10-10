package com.example.shinsei.dto;

import com.example.shinsei.entity.RequestType;

public class RequestTypeResponse {

    private final Long id;
    private final String code;
    private final String name;
    private final boolean requiresAmount;
    private final boolean requiresPeriod;

    public RequestTypeResponse(Long id, String code, String name, boolean requiresAmount, boolean requiresPeriod) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.requiresAmount = requiresAmount;
        this.requiresPeriod = requiresPeriod;
    }

    public static RequestTypeResponse from(RequestType requestType) {
        return new RequestTypeResponse(requestType.getId(), requestType.getCode(), requestType.getName(),
                requestType.isRequiresAmount(), requestType.isRequiresPeriod());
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
