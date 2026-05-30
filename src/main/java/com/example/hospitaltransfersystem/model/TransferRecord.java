package com.example.hospitaltransfersystem.model;

import com.example.hospitaltransfersystem.enums.TransferStatus;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Bir transferin tüm geçmişini tutar.
 * Tamamlanan görevler listesinde gösterilir.
 *
 * Veri yapısı notu:
 *   - route: ArrayList — rota adımları, sıralı erişim O(1)
 */
public class TransferRecord {

    private static int counter = 1;

    private final String recordId;
    private final Patient patient;
    private final Hospital sourceHospital;
    private Hospital destinationHospital;
    private final TransferUnit unit;
    private TransferStatus status;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;
    private final List<Hospital> route;     // ArrayList — ara duraklar dahil rota
    private final List<GeoPoint> geoRoute;  // Harita animasyonu için tam rota
    private double totalDistanceKm;
    private String notes;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public TransferRecord(Patient patient, Hospital source,
                          Hospital destination, TransferUnit unit) {
        this.recordId            = "TR-" + String.format("%04d", counter++);
        this.patient             = patient;
        this.sourceHospital      = source;
        this.destinationHospital = destination;
        this.unit                = unit;
        this.status              = TransferStatus.PENDING;
        this.startTime           = LocalDateTime.now();
        this.route               = new ArrayList<>();
        this.geoRoute            = new ArrayList<>();
        this.totalDistanceKm     = 0.0;
    }

    public void complete() {
        this.status  = TransferStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
    }

    public void cancel(String reason) {
        this.status = TransferStatus.CANCELLED;
        this.notes  = reason;
        this.endTime = LocalDateTime.now();
    }

    public long getDurationMinutes() {
        if (endTime == null) return 0;
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }

    // --- Getters / Setters ---
    public String getRecordId()                       { return recordId; }
    public Patient getPatient()                       { return patient; }
    public Hospital getSourceHospital()               { return sourceHospital; }
    public Hospital getDestinationHospital()          { return destinationHospital; }
    public void setDestinationHospital(Hospital h)    { this.destinationHospital = h; }
    public TransferUnit getUnit()                     { return unit; }
    public TransferStatus getStatus()                 { return status; }
    public void setStatus(TransferStatus s)           { this.status = s; }
    public LocalDateTime getStartTime()               { return startTime; }
    public LocalDateTime getEndTime()                 { return endTime; }
    public List<Hospital> getRoute()                  { return route; }
    public List<GeoPoint> getGeoRoute()               { return geoRoute; }
    public double getTotalDistanceKm()                { return totalDistanceKm; }
    public void setTotalDistanceKm(double d)          { this.totalDistanceKm = d; }
    public String getNotes()                          { return notes; }
    public void setNotes(String n)                    { this.notes = n; }

    @Override
    public String toString() {
        return recordId + " | " + patient.getName() + " | "
                + sourceHospital.getName() + " → " + destinationHospital.getName()
                + " | " + status.getLabel()
                + " | " + startTime.format(FMT);
    }
}
