package com.ticketanalyzer.enums;

public enum Priority {
    P1("P1 - Critical"),
    P2("P2 - High"),
    P3("P3 - Medium"),
    P4("P4 - Low");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
