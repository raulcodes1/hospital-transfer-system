package com.example.hospitaltransfersystem.model;

import com.example.hospitaltransfersystem.enums.HospitalSpecialty;
import java.util.ArrayList;
import java.util.List;

/**
 * Bir İstanbul hastanesini temsil eder.
 * Graf düğümü (Node) olarak kullanılır.
 *
 * Veri yapısı notu:
 *   - specialties: ArrayList — uzmanlık alanları listesi, O(1) erişim
 *   - availableBeds: gerçek zamanlı kapasite takibi
 */
public class Hospital {

    private final String id;
    private final String name;
    private final double latitude;
    private final double longitude;
    private final int totalBeds;
    private int availableBeds;
    private final List<HospitalSpecialty> specialties;  // ArrayList — O(1) erişim
    private final String bloodBankTypes;
    private final String district;
    private boolean hasICU;
    private boolean hasHelipads;

    public Hospital(String id, String name, double latitude, double longitude,
                    int totalBeds, boolean hasICU, boolean hasHelipads,
                    String bloodBankTypes, String district) {
        this.id           = id;
        this.name         = name;
        this.latitude     = latitude;
        this.longitude    = longitude;
        this.totalBeds    = totalBeds;
        this.availableBeds = totalBeds;
        this.hasICU       = hasICU;
        this.hasHelipads  = hasHelipads;
        this.bloodBankTypes = bloodBankTypes;
        this.district     = district;
        this.specialties  = new ArrayList<>();
    }

    // --- Kapasite yönetimi ---

    public boolean hasCapacity() {
        return availableBeds > 0;
    }

    public boolean admitPatient() {
        if (!hasCapacity()) return false;
        availableBeds--;
        return true;
    }

    public void dischargePatient() {
        if (availableBeds < totalBeds) availableBeds++;
    }

    // --- Uzmanlık kontrolü ---

    public void addSpecialty(HospitalSpecialty specialty) {
        if (!specialties.contains(specialty)) {
            specialties.add(specialty);
        }
    }

    public boolean hasSpecialty(HospitalSpecialty specialty) {
        return specialties.contains(specialty);
    }

    public boolean acceptsBloodType(String bloodType) {
        return bloodBankTypes.contains(bloodType);
    }

    // --- Getters ---

    public String getId()                          { return id; }
    public String getName()                        { return name; }
    public double getLatitude()                    { return latitude; }
    public double getLongitude()                   { return longitude; }
    public int getTotalBeds()                      { return totalBeds; }
    public int getAvailableBeds()                  { return availableBeds; }
    public List<HospitalSpecialty> getSpecialties(){ return specialties; }
    public String getBloodBankTypes()              { return bloodBankTypes; }
    public String getDistrict()                    { return district; }
    public boolean isHasICU()                      { return hasICU; }
    public boolean isHasHelipads()                 { return hasHelipads; }

    @Override
    public String toString() {
        return name + " (" + availableBeds + "/" + totalBeds + " yatak)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Hospital)) return false;
        return id.equals(((Hospital) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}