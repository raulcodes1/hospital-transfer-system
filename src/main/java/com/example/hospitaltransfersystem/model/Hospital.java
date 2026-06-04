package com.example.hospitaltransfersystem.model;

public class Hospital {

    private final String id;
    private final String name;
    private final double latitude;
    private final double longitude;
    private final int totalBeds;
    private int availableBeds;
    private final String district;

    public Hospital(String id, String name, double latitude, double longitude,
                    int totalBeds, String district) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalBeds = totalBeds;
        this.availableBeds = totalBeds;
        this.district = district;
    }

    public boolean hasCapacity() {
        return availableBeds > 0;
    }

    public boolean admitPatient() {
        if (!hasCapacity()) return false;
        availableBeds--;
        return true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getTotalBeds() { return totalBeds; }
    public int getAvailableBeds() { return availableBeds; }
    public String getDistrict() { return district; }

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
