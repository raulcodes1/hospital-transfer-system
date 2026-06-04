package com.example.hospitaltransfersystem.algorithm;

import com.example.hospitaltransfersystem.model.GeoPoint;
import com.example.hospitaltransfersystem.model.Hospital;
import com.example.hospitaltransfersystem.model.TransferUnit;
import java.util.ArrayList;
import java.util.List;

public final class GeoUtils {

    private static final double ROAD_FACTOR = 1.25;

    private GeoUtils() {}

    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public static double roadDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        return haversineKm(lat1, lon1, lat2, lon2) * ROAD_FACTOR;
    }

    public static Hospital findNearestHospitalWithCapacity(double lat, double lon,
                                                           List<Hospital> hospitals) {
        Hospital nearest = null;
        double minDist = Double.MAX_VALUE;
        for (Hospital h : hospitals) {
            if (!h.hasCapacity()) continue;
            double d = haversineKm(lat, lon, h.getLatitude(), h.getLongitude());
            if (d < minDist) {
                minDist = d;
                nearest = h;
            }
        }
        return nearest;
    }

    public static TransferUnit findNearestAvailableAmbulance(double lat, double lon,
                                                             List<TransferUnit> units) {
        TransferUnit nearest = null;
        double minDist = Double.MAX_VALUE;
        for (TransferUnit u : units) {
            if (!u.isAvailable()) continue;
            double d = haversineKm(lat, lon, u.getCurrentLat(), u.getCurrentLon());
            if (d < minDist) {
                minDist = d;
                nearest = u;
            }
        }
        return nearest;
    }

    public static List<GeoPoint> interpolate(double lat1, double lon1,
                                              double lat2, double lon2, int steps) {
        List<GeoPoint> points = new ArrayList<>(steps + 1);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            points.add(GeoPoint.waypoint(
                    lat1 + (lat2 - lat1) * t,
                    lon1 + (lon2 - lon1) * t));
        }
        return points;
    }
}
