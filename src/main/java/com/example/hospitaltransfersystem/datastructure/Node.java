package com.example.hospitaltransfersystem.datastructure;

import com.example.hospitaltransfersystem.model.Hospital;

/**
 * Graf düğümü — her hastane bir Node'dur.
 * Dijkstra algoritmasında mesafe karşılaştırması için Comparable implement eder.
 */
public class Node implements Comparable<Node> {

    private final Hospital hospital;
    private double distance;    // Dijkstra'da kaynak düğümden mesafe
    private Node previous;      // En kısa yol için önceki düğüm

    public Node(Hospital hospital) {
        this.hospital = hospital;
        this.distance = Double.MAX_VALUE;   // Başlangıçta sonsuz
        this.previous = null;
    }

    @Override
    public int compareTo(Node other) {
        return Double.compare(this.distance, other.distance);
    }

    // --- Getters / Setters ---
    public Hospital getHospital()           { return hospital; }
    public double getDistance()             { return distance; }
    public void setDistance(double d)       { this.distance = d; }
    public Node getPrevious()               { return previous; }
    public void setPrevious(Node p)         { this.previous = p; }

    @Override
    public String toString() {
        return hospital.getName() + " (d=" + String.format("%.2f", distance) + " km)";
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Node)) return false;
        return hospital.equals(((Node) o).hospital);
    }

    @Override
    public int hashCode() { return hospital.hashCode(); }
}
