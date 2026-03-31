package com.ucm.model.enums;

public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH;

    public int numericValue() {
        return switch (this) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
        };
    }
}
