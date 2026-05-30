package com.example.hospitaltransfersystem.algorithm;

import com.example.hospitaltransfersystem.datastructure.Edge;
import com.example.hospitaltransfersystem.datastructure.Graph;
import com.example.hospitaltransfersystem.datastructure.Node;
import com.example.hospitaltransfersystem.model.Hospital;
import java.util.*;

/**
 * Dijkstra En Kısa Yol Algoritması.
 *
 * Karmaşıklık: O((V + E) log V)
 *   V = hastane sayısı, E = yol bağlantısı sayısı
 *   PriorityQueue ile optimize edilmiş versiyon.
 *
 * Çıktı:
 *   - distanceTo(Hospital): kaynak → hedef mesafesi
 *   - pathTo(Hospital):     kaynak → hedef rota listesi
 */
public class DijkstraAlgorithm {

    private final Graph graph;
    private Map<Node, Double> distances;    // HashMap — O(1) mesafe erişimi
    private Map<Node, Node> previousNodes;  // HashMap — O(1) yol takibi
    private Hospital lastSource;

    public DijkstraAlgorithm(Graph graph) {
        this.graph         = graph;
        this.distances     = new HashMap<>();
        this.previousNodes = new HashMap<>();
        this.lastSource    = null;
    }

    /**
     * Verilen kaynak hastaneden tüm diğer hastanelere
     * en kısa mesafeleri hesaplar.
     *
     * @param source Başlangıç hastanesi
     */
    public void compute(Hospital source) {
        this.lastSource = source;
        distances.clear();
        previousNodes.clear();

        Node sourceNode = graph.getNode(source);
        if (sourceNode == null) return;

        // PriorityQueue (min-heap) — O(log V) ekleme/çıkarma
        PriorityQueue<Node> pq = new PriorityQueue<>();

        // Tüm düğümleri sonsuz mesafeyle başlat — O(V)
        for (Node node : graph.getAllNodes()) {
            node.setDistance(Double.MAX_VALUE);
            node.setPrevious(null);
            distances.put(node, Double.MAX_VALUE);
        }

        // Kaynak düğümün mesafesi = 0
        sourceNode.setDistance(0.0);
        distances.put(sourceNode, 0.0);
        pq.offer(sourceNode);

        // Ana Dijkstra döngüsü — O((V + E) log V)
        while (!pq.isEmpty()) {
            Node current = pq.poll();   // En yakın düğümü al — O(log V)

            // Bu düğüm zaten daha kısa yolla işlendiyse atla
            if (current.getDistance() > distances.getOrDefault(current, Double.MAX_VALUE)) {
                continue;
            }

            // Komşuları güncelle — O(degree(v))
            for (Edge edge : graph.getEdges(current)) {
                Node neighbor = edge.getTarget();
                double newDist = distances.get(current) + edge.getWeight();

                if (newDist < distances.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    distances.put(neighbor, newDist);
                    neighbor.setDistance(newDist);
                    previousNodes.put(neighbor, current);
                    pq.offer(neighbor);  // O(log V)
                }
            }
        }
    }

    /**
     * Kaynak → hedef mesafeyi döndürür.
     * compute() çağrılmış olmalı.
     */
    public double distanceTo(Hospital destination) {
        Node destNode = graph.getNode(destination);
        if (destNode == null) return Double.MAX_VALUE;
        return distances.getOrDefault(destNode, Double.MAX_VALUE);
    }

    /**
     * Kaynak → hedef rota listesi döndürür.
     * Liste kaynak dahil tüm ara hastaneleri içerir.
     */
    public List<Hospital> pathTo(Hospital destination) {
        Node destNode = graph.getNode(destination);
        if (destNode == null) return Collections.emptyList();

        LinkedList<Hospital> path = new LinkedList<>();
        Node current = destNode;

        while (current != null) {
            path.addFirst(current.getHospital());
            current = previousNodes.get(current);
        }

        // Eğer kaynak yok ise (ulaşılamaz düğüm)
        if (lastSource != null && !path.isEmpty()
                && !path.getFirst().equals(lastSource)) {
            return Collections.emptyList();
        }

        return path;
    }

    /**
     * Tüm hastaneleri mesafeye göre sıralı döndürür.
     * En yakın hastane ilk sıradadır.
     */
    public List<Map.Entry<Hospital, Double>> getSortedDistances() {
        List<Map.Entry<Hospital, Double>> result = new ArrayList<>();

        for (Map.Entry<Node, Double> entry : distances.entrySet()) {
            if (entry.getValue() < Double.MAX_VALUE) {
                result.add(Map.entry(entry.getKey().getHospital(), entry.getValue()));
            }
        }

        result.sort(Map.Entry.comparingByValue());
        return result;
    }

    public boolean isReachable(Hospital destination) {
        return distanceTo(destination) < Double.MAX_VALUE;
    }
}
