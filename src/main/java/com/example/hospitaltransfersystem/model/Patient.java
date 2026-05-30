package com.example.hospitaltransfersystem.model;

import com.example.hospitaltransfersystem.enums.HospitalSpecialty;
import com.example.hospitaltransfersystem.enums.UrgencyLevel;
import java.time.LocalDateTime;
import java.util.HashSet;   // HashSet — benzersiz alerji listesi O(1) arama
import java.util.Set;

/**
 * Transfer edilecek hastayı temsil eder.
 *
 * Veri yapısı notu:
 *   - allergies: HashSet — alerji araması O(1), tekrar yok
 */
public class Patient {

    private final String id;
    private final String name;
    private final int age;
    private final String bloodType;           // "A+", "B-", "O+", "AB+" vb.
    private final HospitalSpecialty requiredSpecialty;
    private final UrgencyLevel urgencyLevel;
    private final String condition;           // Tanı / şikayet
    private final Set<String> allergies;      // HashSet — O(1) arama
    private final Hospital sourceHospital;    // Geldiği / çağrı yapılan hastane
    private final double homeLatitude;        // Hasta evi — İstanbul ilçe koordinatı
    private final double homeLongitude;
    private final String homeDistrict;
    private final LocalDateTime callTime;     // Çağrı zamanı
    private boolean isTransferred;

    public Patient(String id, String name, int age, String bloodType,
                   HospitalSpecialty requiredSpecialty, UrgencyLevel urgencyLevel,
                   String condition, Hospital sourceHospital,
                   double homeLatitude, double homeLongitude, String homeDistrict) {
        this.id                = id;
        this.name              = name;
        this.age               = age;
        this.bloodType         = bloodType;
        this.requiredSpecialty = requiredSpecialty;
        this.urgencyLevel      = urgencyLevel;
        this.condition         = condition;
        this.sourceHospital    = sourceHospital;
        this.homeLatitude      = homeLatitude;
        this.homeLongitude     = homeLongitude;
        this.homeDistrict      = homeDistrict;
        this.callTime          = LocalDateTime.now();
        this.allergies         = new HashSet<>();
        this.isTransferred     = false;
    }

    // --- Öncelik hesaplama (multi-faktör) ---

    /**
     * Öncelik skoru hesaplar. Yüksek skor = daha acil.
     *   Yaş faktörü:     +20 (65+), +15 (0-5)
     *   Aciliyet:        +40 CRITICAL, +30 HIGH, +15 MEDIUM
     *   Alerji riski:    +10 (herhangi bir ilaç alerjisi varsa)
     *   Bekleme süresi:  her geçen dakika +1 (max +20)
     */
    public int calculatePriorityScore() {
        int score = 0;

        // Yaş faktörü
        if (age >= 65) score += 20;
        else if (age <= 5) score += 15;

        // Aciliyet seviyesi
        switch (urgencyLevel) {
            case CRITICAL -> score += 40;
            case HIGH     -> score += 30;
            case MEDIUM   -> score += 15;
            default       -> score += 5;
        }

        // Alerji riski
        if (!allergies.isEmpty()) score += 10;

        // Bekleme süresi bonusu (dakika başına +1, max 20)
        long waitMinutes = java.time.Duration.between(callTime, LocalDateTime.now()).toMinutes();
        score += Math.min((int) waitMinutes, 20);

        return score;
    }

    public void addAllergy(String allergy) { allergies.add(allergy); }
    public boolean hasAllergy(String allergy) { return allergies.contains(allergy); }

    // --- Getters ---
    public String getId()                           { return id; }
    public String getName()                         { return name; }
    public int getAge()                             { return age; }
    public String getBloodType()                    { return bloodType; }
    public HospitalSpecialty getRequiredSpecialty() { return requiredSpecialty; }
    public UrgencyLevel getUrgencyLevel()           { return urgencyLevel; }
    public String getCondition()                    { return condition; }
    public Set<String> getAllergies()               { return allergies; }
    public Hospital getSourceHospital()             { return sourceHospital; }
    public double getHomeLatitude()                 { return homeLatitude; }
    public double getHomeLongitude()                { return homeLongitude; }
    public String getHomeDistrict()                 { return homeDistrict; }
    public LocalDateTime getCallTime()              { return callTime; }
    public boolean isTransferred()                  { return isTransferred; }
    public void setTransferred(boolean b)           { this.isTransferred = b; }

    @Override
    public String toString() {
        return name + " | " + urgencyLevel.getLabel() + " | " + requiredSpecialty.getLabel();
    }
}
