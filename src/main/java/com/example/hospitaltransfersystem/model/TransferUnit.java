package com.example.hospitaltransfersystem.model;

/**
 * Nakil aracını (ambulans) temsil eder.
 * Graf üzerinde hareket eden aktif birim.
 */
public class TransferUnit {

    private final String id;
    private final String plateNumber;
    private Hospital currentLocation;   // Şu an hangi hastanede/yolda
    private boolean isAvailable;
    private Patient currentPatient;     // Taşınan hasta (null = boş)
    private double currentLat;
    private double currentLon;

    public TransferUnit(String id, String plateNumber, Hospital startLocation) {
        this.id              = id;
        this.plateNumber     = plateNumber;
        this.currentLocation = startLocation;
        this.currentLat      = startLocation.getLatitude();
        this.currentLon      = startLocation.getLongitude();
        this.isAvailable     = true;
        this.currentPatient  = null;
    }

    public boolean assignPatient(Patient patient) {
        if (!isAvailable) return false;
        this.currentPatient = patient;
        this.isAvailable    = false;
        return true;
    }

    public void completeTransfer() {
        this.currentPatient = null;
        this.isAvailable    = true;
    }

    // --- Getters / Setters ---
    public String getId()                         { return id; }
    public String getPlateNumber()                { return plateNumber; }
    public Hospital getCurrentLocation()          { return currentLocation; }
    public void setCurrentLocation(Hospital h)    { this.currentLocation = h; }
    public boolean isAvailable()                  { return isAvailable; }
    public void setAvailable(boolean b)           { this.isAvailable = b; }
    public Patient getCurrentPatient()            { return currentPatient; }
    public double getCurrentLat()                 { return currentLat; }
    public double getCurrentLon()                 { return currentLon; }
    public void setCurrentLat(double lat)         { this.currentLat = lat; }
    public void setCurrentLon(double lon)         { this.currentLon = lon; }

    @Override
    public String toString() {
        String status = isAvailable ? "Müsait" : "Görevde";
        return plateNumber + " — " + currentLocation.getName() + " [" + status + "]";
    }
}
