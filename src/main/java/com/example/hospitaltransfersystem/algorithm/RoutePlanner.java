package com.example.hospitaltransfersystem.algorithm;

import com.example.hospitaltransfersystem.model.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Ambulans transfer rotası planlayıcı.
 *
 * Rota: Ambulans konumu → Hasta evi (pickup) → Dijkstra ile hastane ağı → Hedef hastane
 */
public class RoutePlanner {

    private static final int INTERPOLATION_STEPS = 12;

    private final DijkstraAlgorithm dijkstra;

    public RoutePlanner(DijkstraAlgorithm dijkstra) {
        this.dijkstra = dijkstra;
    }

    public RouteResult planRoute(TransferUnit unit, Patient patient, Hospital destination) {
        Hospital ambulanceStart = unit.getCurrentLocation();
        double homeLat = patient.getHomeLatitude();
        double homeLon = patient.getHomeLongitude();

        dijkstra.compute(patient.getSourceHospital());
        List<Hospital> hospitalPath = dijkstra.pathTo(destination);
        if (hospitalPath.isEmpty()) {
            hospitalPath = List.of(patient.getSourceHospital(), destination);
        }

        List<GeoPoint> waypoints = new ArrayList<>();
        double totalKm = 0.0;

        // 1. Ambulans başlangıç
        waypoints.add(GeoPoint.ambulance(
                unit.getPlateNumber(),
                ambulanceStart.getLatitude(),
                ambulanceStart.getLongitude()));

        // 2. Ambulans → Hasta evi
        totalKm += addInterpolated(waypoints,
                ambulanceStart.getLatitude(), ambulanceStart.getLongitude(),
                homeLat, homeLon);
        waypoints.add(GeoPoint.patientHome(patient.getName() + " — Ev", homeLat, homeLon));

        // 3. Hasta evi → Dijkstra rotası
        Hospital prev = ambulanceStart;
        double prevLat = homeLat, prevLon = homeLon;

        for (int i = 0; i < hospitalPath.size(); i++) {
            Hospital h = hospitalPath.get(i);
            if (i == 0 && h.equals(ambulanceStart)) continue;

            totalKm += addInterpolated(waypoints, prevLat, prevLon, h.getLatitude(), h.getLongitude());
            waypoints.add(GeoPoint.fromHospital(h));
            prevLat = h.getLatitude();
            prevLon = h.getLongitude();
            prev = h;
        }

        return new RouteResult(waypoints, totalKm, hospitalPath);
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

    public record RouteResult(List<GeoPoint> waypoints, double totalDistanceKm,
                              List<Hospital> hospitalPath) {}
}
