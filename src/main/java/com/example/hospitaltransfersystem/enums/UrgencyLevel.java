package com.example.hospitaltransfersystem.enums;

public enum UrgencyLevel {
    CRITICAL("Kritik"),
    HIGH("Yüksek"),
    MEDIUM("Orta"),
    LOW("Düşük");

    private final String label;

    UrgencyLevel(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
