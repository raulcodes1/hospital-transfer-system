package com.example.hospitaltransfersystem.model;

/**
 * Harita üzerindeki bir konum noktası (hastane, hasta evi veya ara nokta).
 */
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

    public String toJson() {
        return String.format(
                "{\"label\":\"%s\",\"lat\":%.6f,\"lng\":%.6f,\"type\":\"%s\"}",
                escapeJson(label), latitude, longitude, type.name());
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
