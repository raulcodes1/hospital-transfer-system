package com.example.hospitaltransfersystem.datastructure;

/**
 * Graf kenarı — iki hastane arasındaki yol bağlantısı.
 * Ağırlık = mesafe_km * trafik_katsayisi
 *
 * trafik_katsayisi:
 *   1.0 = normal
 *   1.5 = hafif yoğun
 *   2.0 = yoğun
 *   3.0 = çok yoğun (sabah/akşam trafiği)
 */
public class Edge {

    private final Node target;
    private final double distanceKm;
    private double trafficMultiplier;

    public Edge(Node target, double distanceKm, double trafficMultiplier) {
        this.target            = target;
        this.distanceKm        = distanceKm;
        this.trafficMultiplier = trafficMultiplier;
    }

    /**
     * Gerçek ağırlık = mesafe × trafik katsayısı.
     * Dijkstra bu değeri kullanır.
     */
    public double getWeight() {
        return distanceKm * trafficMultiplier;
    }

    public Node getTarget()                       { return target; }
    public double getDistanceKm()                 { return distanceKm; }
    public double getTrafficMultiplier()          { return trafficMultiplier; }
    public void setTrafficMultiplier(double t)    { this.trafficMultiplier = t; }

    @Override
    public String toString() {
        return "→ " + target.getHospital().getName()
                + " (" + distanceKm + " km, trafik x" + trafficMultiplier + ")";
    }
}
