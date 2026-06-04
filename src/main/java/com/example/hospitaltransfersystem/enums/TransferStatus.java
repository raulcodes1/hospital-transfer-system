package com.example.hospitaltransfersystem.enums;

public enum TransferStatus {
    IN_PROGRESS("Transfer Devam Ediyor"),
    COMPLETED("Tamamlandı");

    private final String label;

    TransferStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
