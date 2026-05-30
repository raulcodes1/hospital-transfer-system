package com.example.hospitaltransfersystem.system;

import com.example.hospitaltransfersystem.algorithm.DijkstraAlgorithm;
import com.example.hospitaltransfersystem.algorithm.GeoUtils;
import com.example.hospitaltransfersystem.algorithm.HospitalMatcher;
import com.example.hospitaltransfersystem.algorithm.RoutePlanner;
import com.example.hospitaltransfersystem.datastructure.Graph;
import com.example.hospitaltransfersystem.datastructure.PriorityTransferQueue;
import com.example.hospitaltransfersystem.enums.HospitalSpecialty;
import com.example.hospitaltransfersystem.enums.TransferStatus;
import com.example.hospitaltransfersystem.enums.UrgencyLevel;
import com.example.hospitaltransfersystem.model.*;
import java.util.*;

/**
 * Ana koordinasyon sınıfı.
 * Tüm hastaneleri, araçları ve transfer kayıtlarını yönetir.
 *
 * Veri yapıları özeti:
 *   hospitals      : ArrayList     — O(1) erişim
 *   transferUnits  : ArrayList     — O(1) erişim
 *   transferRecords: ArrayList     — tamamlanan kayıtlar
 *   patientMap     : HashMap       — hasta ID → hasta, O(1) arama
 *   activeRecords  : HashMap       — kayıt ID → aktif transfer, O(1)
 *   transferQueue  : PriorityQueue — öncelik kuyruğu, O(log N)
 *   graph          : Adjacency List + Dijkstra
 */
public class TransferSystem {

    // Veri koleksiyonları
    private final List<Hospital> hospitals;       // ArrayList
    private final List<TransferUnit>   transferUnits;   // ArrayList
    private final List<TransferRecord> transferRecords; // ArrayList — geçmiş

    private final Map<String, Patient> patientMap;     // HashMap O(1)
    private final Map<String, TransferRecord> activeRecords;  // HashMap O(1)

    private final PriorityTransferQueue transferQueue;  // Min-heap O(log N)
    private final Graph                 graph;
    private final DijkstraAlgorithm     dijkstra;
    private final HospitalMatcher       matcher;
    private final RoutePlanner          routePlanner;

    public TransferSystem() {
        this.hospitals       = new ArrayList<>();
        this.transferUnits   = new ArrayList<>();
        this.transferRecords = new ArrayList<>();
        this.patientMap      = new HashMap<>();
        this.activeRecords   = new HashMap<>();
        this.transferQueue   = new PriorityTransferQueue();
        this.graph           = new Graph();
        this.dijkstra        = new DijkstraAlgorithm(graph);
        this.matcher         = new HospitalMatcher(dijkstra);
        this.routePlanner    = new RoutePlanner(dijkstra);

        initializeIstanbulHospitals();
        initializeTransferUnits();
        buildHospitalNetwork();
    }

    // -------------------------------------------------------
    // Başlangıç Verisi: İstanbul Hastaneleri
    // -------------------------------------------------------

    private void initializeIstanbulHospitals() {
        // Gerçek İstanbul hastaneleri (koordinatlar yaklaşık)
        Hospital capa = new Hospital("H01", "İstanbul Üniversitesi Çapa",
                41.0136, 28.9453, 800, true, false, "A+,A-,B+,B-,O+,O-,AB+,AB-", "Fatih");
        capa.addSpecialty(HospitalSpecialty.CARDIOLOGY);
        capa.addSpecialty(HospitalSpecialty.NEUROLOGY);
        capa.addSpecialty(HospitalSpecialty.ONCOLOGY);
        capa.addSpecialty(HospitalSpecialty.GENERAL);
        capa.addSpecialty(HospitalSpecialty.ICU);

        Hospital cerrahpasa = new Hospital("H02", "Cerrahpaşa Tıp Fakültesi",
                41.0175, 28.9319, 700, true, false, "A+,B+,O+,O-,AB+", "Fatih");
        cerrahpasa.addSpecialty(HospitalSpecialty.TRAUMA);
        cerrahpasa.addSpecialty(HospitalSpecialty.GENERAL);
        cerrahpasa.addSpecialty(HospitalSpecialty.NEUROLOGY);
        cerrahpasa.addSpecialty(HospitalSpecialty.ICU);

        Hospital kartal = new Hospital("H03", "Kartal Eğitim Araştırma",
                40.9050, 29.1895, 500, true, false, "A+,B+,O+,AB+", "Kartal");
        kartal.addSpecialty(HospitalSpecialty.ORTHOPEDICS);
        kartal.addSpecialty(HospitalSpecialty.TRAUMA);
        kartal.addSpecialty(HospitalSpecialty.GENERAL);

        Hospital maslak = new Hospital("H04", "Acıbadem Maslak",
                41.1073, 29.0194, 300, true, true, "A+,A-,B+,O+,O-,AB+,AB-", "Sarıyer");
        maslak.addSpecialty(HospitalSpecialty.CARDIOLOGY);
        maslak.addSpecialty(HospitalSpecialty.ONCOLOGY);
        maslak.addSpecialty(HospitalSpecialty.NEUROLOGY);

        Hospital sisli = new Hospital("H05", "Şişli Etfal Eğitim Araştırma",
                41.0614, 28.9872, 600, true, false, "A+,B+,B-,O+,O-,AB+", "Şişli");
        sisli.addSpecialty(HospitalSpecialty.BURN);
        sisli.addSpecialty(HospitalSpecialty.PEDIATRICS);
        sisli.addSpecialty(HospitalSpecialty.GENERAL);

        Hospital umraniye = new Hospital("H06", "Ümraniye Eğitim Araştırma",
                41.0165, 29.1218, 450, true, false, "A+,B+,O+,AB+", "Ümraniye");
        umraniye.addSpecialty(HospitalSpecialty.GENERAL);
        umraniye.addSpecialty(HospitalSpecialty.ORTHOPEDICS);
        umraniye.addSpecialty(HospitalSpecialty.TRAUMA);

        Hospital bagcilar = new Hospital("H07", "Bağcılar Eğitim Araştırma",
                41.0395, 28.8558, 550, true, false, "A+,B+,O+,O-,AB+", "Bağcılar");
        bagcilar.addSpecialty(HospitalSpecialty.CARDIOLOGY);
        bagcilar.addSpecialty(HospitalSpecialty.GENERAL);
        bagcilar.addSpecialty(HospitalSpecialty.ICU);

        Hospital basaksehir = new Hospital("H08", "Başakşehir Çam ve Sakura Şehir",
                41.0921, 28.8024, 2682, true, true, "A+,A-,B+,B-,O+,O-,AB+,AB-", "Başakşehir");
        basaksehir.addSpecialty(HospitalSpecialty.CARDIOLOGY);
        basaksehir.addSpecialty(HospitalSpecialty.NEUROLOGY);
        basaksehir.addSpecialty(HospitalSpecialty.ONCOLOGY);
        basaksehir.addSpecialty(HospitalSpecialty.TRAUMA);
        basaksehir.addSpecialty(HospitalSpecialty.BURN);
        basaksehir.addSpecialty(HospitalSpecialty.PEDIATRICS);
        basaksehir.addSpecialty(HospitalSpecialty.ICU);

        Hospital memorial = new Hospital("H09", "Memorial Şişli Hastanesi",
                41.0622, 28.9948, 450, true, true, "A+,A-,B+,O+,O-,AB+,AB-", "Şişli");
        memorial.addSpecialty(HospitalSpecialty.CARDIOLOGY);
        memorial.addSpecialty(HospitalSpecialty.ONCOLOGY);
        memorial.addSpecialty(HospitalSpecialty.GENERAL);
        memorial.addSpecialty(HospitalSpecialty.ICU);

        Hospital medicalPark = new Hospital("H10", "Medical Park Göztepe",
                40.9722, 29.0758, 380, true, true, "A+,B+,O+,AB+,AB-", "Kadıköy");
        medicalPark.addSpecialty(HospitalSpecialty.ORTHOPEDICS);
        medicalPark.addSpecialty(HospitalSpecialty.TRAUMA);
        medicalPark.addSpecialty(HospitalSpecialty.NEUROLOGY);
        medicalPark.addSpecialty(HospitalSpecialty.ICU);

        Collections.addAll(hospitals,
                capa, cerrahpasa, kartal, maslak, sisli, umraniye, bagcilar, basaksehir,
                memorial, medicalPark);

        // Graf düğümleri oluştur
        for (Hospital h : hospitals) {
            graph.addHospital(h);
        }
    }

    private void initializeTransferUnits() {
        transferUnits.add(new TransferUnit("A01", "34 AKL 001", hospitals.get(0)));
        transferUnits.add(new TransferUnit("A02", "34 AKL 002", hospitals.get(1)));
        transferUnits.add(new TransferUnit("A03", "34 AKL 003", hospitals.get(2)));
        transferUnits.add(new TransferUnit("A04", "34 AKL 004", hospitals.get(4)));
        transferUnits.add(new TransferUnit("A05", "34 AKL 005", hospitals.get(7)));
        transferUnits.add(new TransferUnit("A06", "34 AKL 006", hospitals.get(8)));
    }

    /**
     * İstanbul hastaneleri arası yol ağı.
     * Kenar ağırlığı = mesafe(km) × trafik katsayısı
     */
    private void buildHospitalNetwork() {
        Hospital capa       = hospitals.get(0);
        Hospital cerrahpasa = hospitals.get(1);
        Hospital kartal     = hospitals.get(2);
        Hospital maslak     = hospitals.get(3);
        Hospital sisli      = hospitals.get(4);
        Hospital umraniye   = hospitals.get(5);
        Hospital bagcilar   = hospitals.get(6);
        Hospital basaksehir = hospitals.get(7);
        Hospital memorial     = hospitals.get(8);
        Hospital medicalPark  = hospitals.get(9);

        graph.addEdge(capa,       cerrahpasa, 2.5,  1.3, true);
        graph.addEdge(capa,       sisli,      6.2,  1.5, true);
        graph.addEdge(capa,       bagcilar,   8.5,  1.8, true);
        graph.addEdge(cerrahpasa, bagcilar,   7.0,  1.6, true);
        graph.addEdge(sisli,      maslak,     7.8,  1.4, true);
        graph.addEdge(sisli,      basaksehir, 18.0, 2.0, true);
        graph.addEdge(sisli,      memorial,   2.0,  1.2, true);
        graph.addEdge(bagcilar,   basaksehir, 6.5,  1.5, true);
        graph.addEdge(maslak,     umraniye,   12.0, 1.7, true);
        graph.addEdge(kartal,     umraniye,   15.0, 1.6, true);
        graph.addEdge(umraniye,   capa,       22.0, 2.5, true);
        graph.addEdge(umraniye,   medicalPark, 4.0, 1.3, true);
        graph.addEdge(basaksehir, bagcilar,   6.5,  1.5, true);
        graph.addEdge(capa,       maslak,     14.0, 1.9, true);
        graph.addEdge(memorial,   maslak,     5.5,  1.4, true);
        graph.addEdge(medicalPark, kartal,    6.0,  1.5, true);
        graph.addEdge(medicalPark, umraniye,  4.0,  1.3, true);
    }

    // -------------------------------------------------------
    // Transfer İş Akışı
    // -------------------------------------------------------

    /** Konum ve hasta kriterlerine göre hastane sıralaması (kayıt olmadan önizleme). */
    public List<Map.Entry<Hospital, Double>> previewHospitalRanking(
            Hospital source, HospitalSpecialty specialty, UrgencyLevel urgency,
            String bloodType, double homeLat, double homeLon) {
        Patient preview = new Patient("PREVIEW", "Önizleme", 30, bloodType, specialty,
                urgency, "", source, homeLat, homeLon, "İstanbul");
        return matcher.rankHospitals(preview, hospitals);
    }

    public Hospital findBestHospitalPreview(Hospital source, HospitalSpecialty specialty,
                                            UrgencyLevel urgency, String bloodType,
                                            double homeLat, double homeLon) {
        Patient preview = new Patient("PREVIEW", "Önizleme", 30, bloodType, specialty,
                urgency, "", source, homeLat, homeLon, "İstanbul");
        return matcher.findBestHospital(preview, hospitals);
    }

    /**
     * Yeni hasta oluşturur ve öncelik kuyruğuna ekler.
     */
    public Patient registerPatient(String name, int age, String bloodType,
                                   HospitalSpecialty specialty, UrgencyLevel urgency,
                                   String condition, Hospital source,
                                   double homeLat, double homeLon, String district) {
        String id = "P-" + String.format("%04d", patientMap.size() + 1);
        Patient p = new Patient(id, name, age, bloodType, specialty, urgency,
                condition, source, homeLat, homeLon, district);
        patientMap.put(id, p);
        transferQueue.enqueue(p);
        return p;
    }

    /** Hasta kriterlerine göre uygun hastaneleri skorla sıralar. */
    public List<Map.Entry<Hospital, Double>> rankHospitalsForPatient(Patient patient) {
        return matcher.rankHospitals(patient, hospitals);
    }

    /** Hasta için en uygun hedef hastaneyi döndürür (önizleme). */
    public Hospital findBestHospitalFor(Patient patient) {
        return matcher.findBestHospital(patient, hospitals);
    }

    /**
     * Belirli bir hasta için ambulans gönderir (kuyruk atlanır).
     */
    public TransferRecord dispatchAmbulance(Patient patient) {
        if (patient.isTransferred()) return null;

        transferQueue.remove(patient);

        Hospital destination = matcher.findBestHospital(patient, hospitals);
        if (destination == null) return null;

        TransferUnit unit = findAvailableUnit(patient.getSourceHospital());
        if (unit == null) return null;

        TransferRecord record = new TransferRecord(
                patient, patient.getSourceHospital(), destination, unit);

        RoutePlanner.RouteResult routeResult = routePlanner.planRoute(unit, patient, destination);
        record.getRoute().addAll(routeResult.hospitalPath());
        record.getGeoRoute().addAll(routeResult.waypoints());
        record.setTotalDistanceKm(routeResult.totalDistanceKm());

        unit.assignPatient(patient);
        destination.admitPatient();
        patient.setTransferred(true);

        record.setStatus(TransferStatus.IN_PROGRESS);
        activeRecords.put(record.getRecordId(), record);
        transferRecords.add(record);
        return record;
    }

    public Hospital findNearestHospital(double lat, double lon) {
        return GeoUtils.findNearestHospital(lat, lon, hospitals);
    }

    /**
     * Kuyruktan en acil hastayı alır, uygun hastane ve araç atar,
     * transfer kaydı oluşturur.
     *
     * @return Oluşturulan TransferRecord veya null
     */
    public TransferRecord processNextTransfer() {
        if (transferQueue.isEmpty()) return null;

        Patient patient = transferQueue.dequeue();

        // Uygun hastane bul (multi-kriterli)
        Hospital destination = matcher.findBestHospital(patient, hospitals);
        if (destination == null) {
            transferQueue.enqueue(patient); // Geri koy
            return null;
        }

        // Müsait araç bul
        TransferUnit unit = findAvailableUnit(patient.getSourceHospital());
        if (unit == null) return null;

        // Transfer kaydı oluştur
        TransferRecord record = new TransferRecord(
                patient, patient.getSourceHospital(), destination, unit);

        // Tam rota: ambulans → ev → hastane ağı (Dijkstra)
        RoutePlanner.RouteResult routeResult = routePlanner.planRoute(
                unit, patient, destination);
        record.getRoute().addAll(routeResult.hospitalPath());
        record.getGeoRoute().addAll(routeResult.waypoints());
        record.setTotalDistanceKm(routeResult.totalDistanceKm());

        // Kaynaklar güncelle
        unit.assignPatient(patient);
        destination.admitPatient();
        patient.setTransferred(true);

        record.setStatus(TransferStatus.IN_PROGRESS);
        activeRecords.put(record.getRecordId(), record);
        transferRecords.add(record);

        return record;
    }

    public void completeTransfer(String recordId) {
        TransferRecord record = activeRecords.remove(recordId);
        if (record == null) return;
        record.complete();
        record.getUnit().completeTransfer();
    }

    private TransferUnit findAvailableUnit(Hospital nearSource) {
        // Önce kaynak hastanedeki araçları dene
        for (TransferUnit u : transferUnits) {
            if (u.isAvailable() && u.getCurrentLocation().equals(nearSource)) return u;
        }
        // Yoksa herhangi bir müsait araç
        for (TransferUnit u : transferUnits) {
            if (u.isAvailable()) return u;
        }
        return null;
    }

    // --- Getters ---
    public List<Hospital>         getHospitals()       { return Collections.unmodifiableList(hospitals); }
    public List<TransferUnit>     getTransferUnits()   { return Collections.unmodifiableList(transferUnits); }
    public List<TransferRecord>   getTransferRecords() { return Collections.unmodifiableList(transferRecords); }
    public Map<String,TransferRecord> getActiveRecords(){ return Collections.unmodifiableMap(activeRecords); }
    public PriorityTransferQueue  getTransferQueue()   { return transferQueue; }
    public Graph                  getGraph()           { return graph; }
    public DijkstraAlgorithm      getDijkstra()        { return dijkstra; }
    public RoutePlanner          getRoutePlanner()     { return routePlanner; }
    public HospitalMatcher        getMatcher()         { return matcher; }
}
