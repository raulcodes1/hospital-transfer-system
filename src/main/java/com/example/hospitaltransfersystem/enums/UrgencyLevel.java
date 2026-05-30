package com.example.hospitaltransfersystem.enums;

/**
 * Hasta transfer aciliyet seviyeleri.
 * Öncelik kuyruğunda sıralama için kullanılır.
 * CRITICAL = en yüksek öncelik (en düşük sayısal değer)
 */
public enum UrgencyLevel {
    CRITICAL(1, "Kritik", "Hayati tehlike — 0-15 dk"),
    HIGH(2, "Yüksek", "Acil durum — 15-30 dk"),
    MEDIUM(3, "Orta", "Önemli — 30-60 dk"),
    LOW(4, "Düşük", "Rutin transfer — 1-4 saat");

    private final int priority;       // Düşük sayı = yüksek öncelik
    private final String label;
    private final String description;

    UrgencyLevel(int priority, String label, String description) {
        this.priority = priority;
        this.label = label;
        this.description = description;
    }

    public int getPriority()       { return priority; }
    public String getLabel()       { return label; }
    public String getDescription() { return description; }

    @Override
    public String toString() { return label; }
}
