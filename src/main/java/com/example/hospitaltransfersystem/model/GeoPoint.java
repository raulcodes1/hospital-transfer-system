package com.example.hospitaltransfersystem.model;

public record GeoPoint(String label, double latitude, double longitude, PointType type) {

    public enum PointType {
        HOSPITAL, PATIENT_HOME, AMBULANCE, WAYPOINT
    }

    public static GeoPoint fromHospital(Hospital h) {
        return new GeoPoint(h.getName(), h.getLatitude(), h.getLongitude(), PointType.HOSPITAL);
    }

    public static GeoPoint patientHome(String name, double lat, double lon) {
        return new GeoPoint(name, lat, lon, PointType.PATIENT_HOME);
    }

    public static GeoPoint ambulance(String label, double lat, double lon) {
        return new GeoPoint(label, lat, lon, PointType.AMBULANCE);
    }

    public static GeoPoint waypoint(double lat, double lon) {
        return new GeoPoint("", lat, lon, PointType.WAYPOINT);
    }
}
