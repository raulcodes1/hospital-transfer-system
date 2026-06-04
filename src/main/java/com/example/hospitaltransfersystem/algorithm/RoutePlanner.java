package com.example.hospitaltransfersystem.algorithm;

import com.example.hospitaltransfersystem.model.*;
import java.util.ArrayList;
import java.util.List;

public class RoutePlanner {

    private static final int INTERPOLATION_STEPS = 40;

    public RouteResult planNearestRoute(TransferUnit unit, Patient patient, Hospital destination) {
        double ambLat = unit.getCurrentLat();
        double ambLon = unit.getCurrentLon();
        double homeLat = patient.getHomeLatitude();
        double homeLon = patient.getHomeLongitude();

        List<GeoPoint> waypoints = new ArrayList<>();
        double totalKm = 0.0;

        waypoints.add(GeoPoint.ambulance(unit.getPlateNumber(), ambLat, ambLon));

        totalKm += addInterpolated(waypoints, ambLat, ambLon, homeLat, homeLon);
        waypoints.add(GeoPoint.patientHome(patient.getName() + " — Ev", homeLat, homeLon));

        totalKm += addInterpolated(waypoints, homeLat, homeLon,
                destination.getLatitude(), destination.getLongitude());
        waypoints.add(GeoPoint.fromHospital(destination));

        return new RouteResult(waypoints, totalKm);
    }

    private double addInterpolated(List<GeoPoint> waypoints,
                                   double lat1, double lon1,
                                   double lat2, double lon2) {
        List<GeoPoint> segment = GeoUtils.interpolate(lat1, lon1, lat2, lon2, INTERPOLATION_STEPS);
        for (int i = 1; i < segment.size(); i++) {
            waypoints.add(segment.get(i));
        }
        return GeoUtils.roadDistanceKm(lat1, lon1, lat2, lon2);
    }

    public record RouteResult(List<GeoPoint> waypoints, double totalDistanceKm) {}
}
