package com.example.hospitaltransfersystem.model;

public class TransferUnit {

    private final String id;
    private final String plateNumber;
    private Hospital currentLocation;
    private boolean isAvailable;
    private double currentLat;
    private double currentLon;

    public TransferUnit(String id, String plateNumber, Hospital startLocation) {
        this.id = id;
        this.plateNumber = plateNumber;
        this.currentLocation = startLocation;
        this.currentLat = startLocation.getLatitude();
        this.currentLon = startLocation.getLongitude();
        this.isAvailable = true;
    }

    public boolean assignPatient(Patient patient) {
        if (!isAvailable) return false;
        this.isAvailable = false;
        return true;
    }

    public void completeTransfer() {
        this.isAvailable = true;
    }

    public String getId() { return id; }
    public String getPlateNumber() { return plateNumber; }
    public Hospital getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(Hospital h) { this.currentLocation = h; }
    public boolean isAvailable() { return isAvailable; }
    public double getCurrentLat() { return currentLat; }
    public double getCurrentLon() { return currentLon; }
    public void setCurrentLat(double lat) { this.currentLat = lat; }
    public void setCurrentLon(double lon) { this.currentLon = lon; }

    @Override
    public String toString() {
        String status = isAvailable ? "Müsait" : "Görevde";
        return plateNumber + " — " + currentLocation.getName() + " [" + status + "]";
    }
}
