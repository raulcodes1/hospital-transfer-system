package com.example.hospitaltransfersystem.model;

import com.example.hospitaltransfersystem.enums.TransferStatus;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransferRecord {

    private static int counter = 1;

    private final String recordId;
    private final Patient patient;
    private final Hospital sourceHospital;
    private final Hospital destinationHospital;
    private final TransferUnit unit;
    private TransferStatus status;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;
    private final List<GeoPoint> geoRoute;
    private double totalDistanceKm;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public TransferRecord(Patient patient, Hospital source,
                          Hospital destination, TransferUnit unit) {
        this.recordId = "TR-" + String.format("%04d", counter++);
        this.patient = patient;
        this.sourceHospital = source;
        this.destinationHospital = destination;
        this.unit = unit;
        this.status = TransferStatus.IN_PROGRESS;
        this.startTime = LocalDateTime.now();
        this.geoRoute = new ArrayList<>();
        this.totalDistanceKm = 0.0;
    }

    public void complete() {
        this.status = TransferStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
    }

    public String getRecordId() { return recordId; }
    public Patient getPatient() { return patient; }
    public Hospital getDestinationHospital() { return destinationHospital; }
    public TransferUnit getUnit() { return unit; }
    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus s) { this.status = s; }
    public List<GeoPoint> getGeoRoute() { return geoRoute; }
    public double getTotalDistanceKm() { return totalDistanceKm; }
    public void setTotalDistanceKm(double d) { this.totalDistanceKm = d; }

    @Override
    public String toString() {
        return recordId + " | " + patient.getName() + " | "
                + sourceHospital.getName() + " → " + destinationHospital.getName()
                + " | " + status.getLabel()
                + " | " + startTime.format(FMT);
    }
}
