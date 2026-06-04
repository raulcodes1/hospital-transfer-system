package com.example.hospitaltransfersystem.system;

import com.example.hospitaltransfersystem.algorithm.GeoUtils;
import com.example.hospitaltransfersystem.algorithm.RoutePlanner;
import com.example.hospitaltransfersystem.enums.HospitalSpecialty;
import com.example.hospitaltransfersystem.enums.TransferStatus;
import com.example.hospitaltransfersystem.enums.UrgencyLevel;
import com.example.hospitaltransfersystem.model.*;
import java.util.*;

public class TransferSystem {

    private final List<Hospital> hospitals;
    private final List<TransferUnit> transferUnits;
    private final List<TransferRecord> transferRecords;
    private final Map<String, TransferRecord> activeRecords;
    private final RoutePlanner routePlanner;

    private int patientCounter = 0;
    private double trafficMultiplier = 1.0;

    public TransferSystem() {
        this.hospitals = new ArrayList<>();
        this.transferUnits = new ArrayList<>();
        this.transferRecords = new ArrayList<>();
        this.activeRecords = new HashMap<>();
        this.routePlanner = new RoutePlanner();

        initializeIstanbulHospitals();
        initializeTransferUnits();
    }

    private void initializeIstanbulHospitals() {
        Collections.addAll(hospitals,
                new Hospital("H01", "İstanbul Üniversitesi Çapa", 41.0136, 28.9453, 800, "Fatih"),
                new Hospital("H02", "Cerrahpaşa Tıp Fakültesi", 41.0175, 28.9319, 700, "Fatih"),
                new Hospital("H03", "Kartal Eğitim Araştırma", 40.9050, 29.1895, 500, "Kartal"),
                new Hospital("H04", "Acıbadem Maslak", 41.1073, 29.0194, 300, "Sarıyer"),
                new Hospital("H05", "Şişli Etfal Eğitim Araştırma", 41.0614, 28.9872, 600, "Şişli"),
                new Hospital("H06", "Ümraniye Eğitim Araştırma", 41.0165, 29.1218, 450, "Ümraniye"),
                new Hospital("H07", "Bağcılar Eğitim Araştırma", 41.0395, 28.8558, 550, "Bağcılar"),
                new Hospital("H08", "Başakşehir Çam ve Sakura Şehir", 41.0921, 28.8024, 2682, "Başakşehir"),
                new Hospital("H09", "Memorial Şişli Hastanesi", 41.0622, 28.9948, 450, "Şişli"),
                new Hospital("H10", "Medical Park Göztepe", 40.9722, 29.0758, 380, "Kadıköy"));
    }

    private void initializeTransferUnits() {
        transferUnits.add(new TransferUnit("A01", "34 AKL 001", hospitals.get(0)));
        transferUnits.add(new TransferUnit("A02", "34 AKL 002", hospitals.get(1)));
        transferUnits.add(new TransferUnit("A03", "34 AKL 003", hospitals.get(2)));
        transferUnits.add(new TransferUnit("A04", "34 AKL 004", hospitals.get(4)));
        transferUnits.add(new TransferUnit("A05", "34 AKL 005", hospitals.get(7)));
        transferUnits.add(new TransferUnit("A06", "34 AKL 006", hospitals.get(8)));
    }

    public Patient registerPatient(String name, int age, String bloodType,
                                   HospitalSpecialty specialty, UrgencyLevel urgency,
                                   String condition, Hospital source,
                                   double homeLat, double homeLon, String district) {
        String id = "P-" + String.format("%04d", ++patientCounter);
        return new Patient(id, name, age, bloodType, specialty, urgency,
                condition, source, homeLat, homeLon, district);
    }

    public TransferRecord dispatchAmbulance(Patient patient) {
        if (patient.isTransferred()) return null;

        double homeLat = patient.getHomeLatitude();
        double homeLon = patient.getHomeLongitude();

        TransferUnit unit = GeoUtils.findNearestAvailableAmbulance(
                homeLat, homeLon, transferUnits);
        if (unit == null) return null;

        Hospital destination = GeoUtils.findNearestHospitalWithCapacity(
                homeLat, homeLon, hospitals);
        if (destination == null) return null;

        TransferRecord record = new TransferRecord(
                patient, unit.getCurrentLocation(), destination, unit);

        RoutePlanner.RouteResult routeResult =
                routePlanner.planNearestRoute(unit, patient, destination);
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

    public TransferUnit findNearestAvailableAmbulance(double lat, double lon) {
        return GeoUtils.findNearestAvailableAmbulance(lat, lon, transferUnits);
    }

    public Hospital findNearestHospitalWithCapacity(double lat, double lon) {
        return GeoUtils.findNearestHospitalWithCapacity(lat, lon, hospitals);
    }

    public void setTrafficMultiplier(double multiplier) {
        this.trafficMultiplier = Math.max(0.5, Math.min(3.0, multiplier));
    }

    public double getTrafficMultiplier() {
        return trafficMultiplier;
    }

    public void completeTransfer(String recordId) {
        TransferRecord record = activeRecords.remove(recordId);
        if (record == null) return;
        record.complete();
        TransferUnit unit = record.getUnit();
        unit.completeTransfer();
        unit.setCurrentLocation(record.getDestinationHospital());
        unit.setCurrentLat(record.getDestinationHospital().getLatitude());
        unit.setCurrentLon(record.getDestinationHospital().getLongitude());
    }

    public List<Hospital> getHospitals() {
        return Collections.unmodifiableList(hospitals);
    }

    public List<TransferUnit> getTransferUnits() {
        return Collections.unmodifiableList(transferUnits);
    }

    public List<TransferRecord> getTransferRecords() {
        return Collections.unmodifiableList(transferRecords);
    }

    public Map<String, TransferRecord> getActiveRecords() {
        return Collections.unmodifiableMap(activeRecords);
    }
}
