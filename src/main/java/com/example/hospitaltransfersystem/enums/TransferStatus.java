package com.example.hospitaltransfersystem.enums;

/**
 * Transfer görevinin anlık durumu.
 * UI'da renk kodlaması ve filtreleme için kullanılır.
 */
public enum TransferStatus {
    PENDING("Beklemede"),
    DISPATCHED("Araç Gönderildi"),
    IN_PROGRESS("Transfer Devam Ediyor"),
    ARRIVED("Hastaneye Ulaştı"),
    COMPLETED("Tamamlandı"),
    CANCELLED("İptal Edildi");

    private final String label;

    TransferStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
