package com.ticketanalyzer.enums;

public enum Impact {
    INDIVIDUAL_USER("Individual user"),
    MULTIPLE_USERS("Multiple users"),
    DEPARTMENT("Department"),
    ENTERPRISE_WIDE("Enterprise-wide");

    private final String label;

    Impact(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
