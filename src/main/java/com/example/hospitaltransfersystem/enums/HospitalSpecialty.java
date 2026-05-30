package com.example.hospitaltransfersystem.enums;

/**
 * Hastane uzmanlık alanları.
 * Uygun hastane seçiminde eşleştirme için kullanılır.
 */
public enum HospitalSpecialty {
    CARDIOLOGY("Kardiyoloji"),
    NEUROLOGY("Nöroloji"),
    ONCOLOGY("Onkoloji"),
    ORTHOPEDICS("Ortopedi"),
    PEDIATRICS("Çocuk Hastalıkları"),
    TRAUMA("Travma / Acil Cerrahi"),
    BURN("Yanık Merkezi"),
    GENERAL("Genel Cerrahi"),
    ICU("Yoğun Bakım");

    private final String label;

    HospitalSpecialty(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
