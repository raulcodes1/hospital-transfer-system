package com.example.hospitaltransfersystem.datastructure;

import com.example.hospitaltransfersystem.model.Hospital;
import java.util.*;

/**
 * Ağırlıklı yönlü graf — İstanbul hastane yol ağını temsil eder.
 *
 * Veri yapısı: Adjacency List
 *   Map<Node, List<Edge>>
 *   → HashMap: O(1) düğüm erişimi
 *   → ArrayList: O(1) kenar erişimi, dinamik büyüme
 *
 * Toplam karmaşıklık:
 *   - Alan: O(V + E)
 *   - Düğüm ekleme: O(1)
 *   - Kenar ekleme: O(1)
 *   - Komşu listeleme: O(degree(v))
 */
public class Graph {

    // Adjacency List — her düğümün komşu kenarları
    private final Map<Node, List<Edge>> adjacencyList;  // HashMap + ArrayList

    // Hastane → Node eşlemesi (hızlı arama için)
    private final Map<Hospital, Node> hospitalNodeMap;  // HashMap — O(1) erişim

    public Graph() {
        this.adjacencyList  = new HashMap<>();
        this.hospitalNodeMap = new HashMap<>();
    }

    // -------------------------------------------------------
    // Düğüm ve Kenar Yönetimi
    // -------------------------------------------------------

    /** Grafa yeni bir hastane düğümü ekler. O(1) */
    public Node addHospital(Hospital hospital) {
        Node node = new Node(hospital);
        adjacencyList.put(node, new ArrayList<>());
        hospitalNodeMap.put(hospital, node);
        return node;
    }

    /**
     * İki hastane arasına yönlü kenar ekler.
     * bidirectional = true ise her iki yöne de ekler.
     * O(1)
     */
    public void addEdge(Hospital from, Hospital to,
                        double distanceKm, double trafficMultiplier,
                        boolean bidirectional) {
        Node fromNode = hospitalNodeMap.get(from);
        Node toNode   = hospitalNodeMap.get(to);
        if (fromNode == null || toNode == null) return;

        adjacencyList.get(fromNode).add(new Edge(toNode, distanceKm, trafficMultiplier));

        if (bidirectional) {
            adjacencyList.get(toNode).add(new Edge(fromNode, distanceKm, trafficMultiplier));
        }
    }

    /** Tüm kenarlarda trafik katsayısını günceller (simülasyon için). */
    public void updateAllTraffic(double multiplier) {
        for (List<Edge> edges : adjacencyList.values()) {
            for (Edge e : edges) {
                e.setTrafficMultiplier(multiplier);
            }
        }
    }

    // -------------------------------------------------------
    // Erişim
    // -------------------------------------------------------

    public Node getNode(Hospital hospital) {
        return hospitalNodeMap.get(hospital);
    }

    public List<Edge> getEdges(Node node) {
        return adjacencyList.getOrDefault(node, Collections.emptyList());
    }

    public Set<Node> getAllNodes() {
        return adjacencyList.keySet();
    }

    public int nodeCount() { return adjacencyList.size(); }

    public int edgeCount() {
        return adjacencyList.values().stream().mapToInt(List::size).sum();
    }

    @Override
    public String toString() {
        return "Graf: " + nodeCount() + " hastane, " + edgeCount() + " bağlantı";
    }
}
