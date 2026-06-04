package com.example.hospitaltransfersystem.model;

import com.example.hospitaltransfersystem.enums.HospitalSpecialty;
import com.example.hospitaltransfersystem.enums.UrgencyLevel;

public class Patient {

    private final String id;
    private final String name;
    private final int age;
    private final String bloodType;
    private final HospitalSpecialty requiredSpecialty;
    private final UrgencyLevel urgencyLevel;
    private final Hospital sourceHospital;
    private final double homeLatitude;
    private final double homeLongitude;
    private boolean isTransferred;

    public Patient(String id, String name, int age, String bloodType,
                   HospitalSpecialty requiredSpecialty, UrgencyLevel urgencyLevel,
                   String condition, Hospital sourceHospital,
                   double homeLatitude, double homeLongitude, String district) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.bloodType = bloodType;
        this.requiredSpecialty = requiredSpecialty;
        this.urgencyLevel = urgencyLevel;
        this.sourceHospital = sourceHospital;
        this.homeLatitude = homeLatitude;
        this.homeLongitude = homeLongitude;
        this.isTransferred = false;
    }

    public String getName() { return name; }
    public HospitalSpecialty getRequiredSpecialty() { return requiredSpecialty; }
    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public Hospital getSourceHospital() { return sourceHospital; }
    public double getHomeLatitude() { return homeLatitude; }
    public double getHomeLongitude() { return homeLongitude; }
    public boolean isTransferred() { return isTransferred; }
    public void setTransferred(boolean b) { this.isTransferred = b; }

    @Override
    public String toString() {
        return name + " | " + urgencyLevel.getLabel() + " | " + requiredSpecialty.getLabel();
    }
}
