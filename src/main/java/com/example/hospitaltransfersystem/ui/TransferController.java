package com.example.hospitaltransfersystem.ui;

import com.example.hospitaltransfersystem.enums.HospitalSpecialty;
import com.example.hospitaltransfersystem.enums.UrgencyLevel;
import com.example.hospitaltransfersystem.model.*;
import com.example.hospitaltransfersystem.system.TransferSystem;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import java.net.URL;
import java.util.*;

public class TransferController implements Initializable {

    @FXML private WebView mapView;
    @FXML private ComboBox<HospitalSpecialty> cbSpecialty;
    @FXML private ComboBox<UrgencyLevel> cbUrgency;
    @FXML private TextField tfPatientName;
    @FXML private TextField tfAge;
    @FXML private ComboBox<String> cbBloodType;
    @FXML private TextField tfCondition;
    @FXML private ListView<String> lvRecommended;
    @FXML private ListView<String> lvActive;
    @FXML private ListView<String> lvCompleted;
    @FXML private Label lblStatus;
    @FXML private Label lblMapGuide;
    @FXML private Label lblTraffic;
    @FXML private Label lblGraphInfo;
    @FXML private Label lblBestHospital;
    @FXML private Label lblSelectedLocation;
    @FXML private Label lblSourceHospital;
    @FXML private Slider sliderTraffic;

    private TransferSystem system;
    private MapService mapService;

    private Double selectedLat;
    private Double selectedLon;
    private Hospital selectedSourceHospital;
    private String activeRecordId;

    private final ObservableList<String> recommendedList = FXCollections.observableArrayList();
    private final ObservableList<String> activeList = FXCollections.observableArrayList();
    private final ObservableList<String> completedList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        system = new TransferSystem();
        mapService = new MapService(mapView);

        mapService.setOnLocationSelected(this::onMapLocationSelected);
        mapService.setOnAmbulanceArrived(this::onAmbulanceArrived);

        setupComboBoxes();
        lvRecommended.setItems(recommendedList);
        lvActive.setItems(activeList);
        lvCompleted.setItems(completedList);

        lblMapGuide.setText(
                "Adım 1: Haritada evinizi seçin (kırmızı)\n"
                + "Adım 2: Hasta bilgilerini girin\n"
                + "Adım 3: Ambulans Çağır — rota ve takip başlar");

        sliderTraffic.valueProperty().addListener((obs, o, n) -> {
            system.getGraph().updateAllTraffic(n.doubleValue());
            lblTraffic.setText(String.format("%.1fx", n.doubleValue()));
        });

        updateGraphInfo();
        showAllHospitalsOnMap();
        fillHospitalCatalog();

        mapView.sceneProperty().addListener((o, oldScene, scene) -> {
            if (scene != null) {
                Platform.runLater(() -> {
                    mapService.invalidateSize();
                    showAllHospitalsOnMap();
                });
            }
        });

        Timeline refresh = new Timeline(new KeyFrame(
                javafx.util.Duration.seconds(3), e -> updateActiveAndCompleted()));
        refresh.setCycleCount(Animation.INDEFINITE);
        refresh.play();
    }

    private void setupComboBoxes() {
        cbSpecialty.setItems(FXCollections.observableArrayList(HospitalSpecialty.values()));
        cbUrgency.setItems(FXCollections.observableArrayList(UrgencyLevel.values()));
        cbBloodType.setItems(FXCollections.observableArrayList(
                "A+","A-","B+","B-","O+","O-","AB+","AB-"));
        cbUrgency.getSelectionModel().selectFirst();
        cbSpecialty.getSelectionModel().selectFirst();
        cbBloodType.getSelectionModel().selectFirst();

        cbUrgency.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refreshPreviewIfReady());
        cbSpecialty.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refreshPreviewIfReady());
        cbBloodType.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refreshPreviewIfReady());
    }

    private void showAllHospitalsOnMap() {
        mapService.showInitialHospitals(new ArrayList<>(system.getHospitals()));
    }

    /** Başlangıçta tüm hastaneleri listede göster */
    private void fillHospitalCatalog() {
        recommendedList.clear();
        for (Hospital h : system.getHospitals()) {
            recommendedList.add(formatHospitalLine(h, -1, false));
        }
    }

    private void onMapLocationSelected(double lat, double lon) {
        selectedLat = lat;
        selectedLon = lon;
        selectedSourceHospital = system.findNearestHospital(lat, lon);

        lblSelectedLocation.setText(String.format("Ev seçildi: %.4f, %.4f", lat, lon));
        if (selectedSourceHospital != null) {
            lblSourceHospital.setText("Ambulans: " + selectedSourceHospital.getName()
                    + " (" + selectedSourceHospital.getDistrict() + ", İstanbul)");
        }
        showStatus("Ev konumu kaydedildi. Bilgileri girip Ambulans Çağır'a basın.", false);
        refreshPreviewIfReady();
    }

    private void refreshPreviewIfReady() {
        if (selectedLat == null || selectedSourceHospital == null) return;

        String blood = cbBloodType.getValue() != null ? cbBloodType.getValue() : "O+";
        HospitalSpecialty spec = cbSpecialty.getValue() != null
                ? cbSpecialty.getValue() : HospitalSpecialty.GENERAL;
        UrgencyLevel urg = cbUrgency.getValue() != null
                ? cbUrgency.getValue() : UrgencyLevel.MEDIUM;

        List<Map.Entry<Hospital, Double>> ranked = system.previewHospitalRanking(
                selectedSourceHospital, spec, urg, blood, selectedLat, selectedLon);
        Hospital best = system.findBestHospitalPreview(
                selectedSourceHospital, spec, urg, blood, selectedLat, selectedLon);

        updateRecommendedList(ranked, best);
        mapService.showHospitals(new ArrayList<>(system.getHospitals()), ranked, best);
        mapService.showPatientHome(selectedLat, selectedLon,
                tfPatientName.getText().isBlank() ? "Hasta Evi" : tfPatientName.getText().trim());

        if (best != null) {
            lblBestHospital.setText("★ Hedef: " + best.getName() + " — " + best.getDistrict());
        }
    }

    @FXML
    private void onCallAmbulance() {
        syncSelectionFromMapService();

        if (selectedLat == null || selectedLon == null) {
            showStatus("Önce haritada hasta evini seçin (kırmızı işaret)!", true);
            return;
        }
        String name = tfPatientName.getText().trim();
        String ageStr = tfAge.getText().trim();
        if (name.isEmpty() || ageStr.isEmpty()) {
            showStatus("Hasta adı ve yaş zorunludur!", true);
            return;
        }
        if (selectedSourceHospital == null) {
            selectedSourceHospital = system.findNearestHospital(selectedLat, selectedLon);
        }
        if (selectedSourceHospital == null) {
            showStatus("Yakın hastane bulunamadı!", true);
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);
            String blood = cbBloodType.getValue();
            HospitalSpecialty spec = cbSpecialty.getValue();
            UrgencyLevel urg = cbUrgency.getValue();
            String districtLabel = String.format("İstanbul (%.4f, %.4f)", selectedLat, selectedLon);

            Patient patient = system.registerPatient(
                    name, age, blood, spec, urg, tfCondition.getText().trim(),
                    selectedSourceHospital, selectedLat, selectedLon, districtLabel);

            List<Map.Entry<Hospital, Double>> ranked = system.rankHospitalsForPatient(patient);
            Hospital best = system.findBestHospitalFor(patient);
            updateRecommendedList(ranked, best);

            if (best != null) {
                lblBestHospital.setText("★ Gidilen: " + best.getName() + " — " + best.getDistrict());
            }

            mapService.showPatientHome(selectedLat, selectedLon, name);
            mapService.showHospitals(new ArrayList<>(system.getHospitals()), ranked, best);

            TransferRecord record = system.dispatchAmbulance(patient);
            if (record == null) {
                showStatus("Uygun hastane veya müsait ambulans yok!", true);
                return;
            }

            activeRecordId = record.getRecordId();
            activeList.add(0, record.toString() + String.format(" | %.1f km", record.getTotalDistanceKm()));

            mapService.drawRoute(record.getGeoRoute());
            int duration = Math.max(12000, (int) (record.getTotalDistanceKm() * 600));
            mapService.animateAmbulance(record.getGeoRoute(), duration);

            showStatus(String.format(
                    "🚑 %s → ev → %s (%.1f km). Ambulans haritada izleniyor…",
                    record.getUnit().getPlateNumber(),
                    record.getDestinationHospital().getName(),
                    record.getTotalDistanceKm()), false);

            tfPatientName.clear();
            tfAge.clear();
            tfCondition.clear();

        } catch (NumberFormatException e) {
            showStatus("Yaş geçerli bir sayı olmalıdır!", true);
        }
    }

    private void syncSelectionFromMapService() {
        if (mapService.hasMapSelection()) {
            selectedLat = mapService.getLastLat();
            selectedLon = mapService.getLastLng();
            if (selectedSourceHospital == null) {
                selectedSourceHospital = system.findNearestHospital(selectedLat, selectedLon);
            }
        }
    }

    private void onAmbulanceArrived() {
        if (activeRecordId != null && system.getActiveRecords().containsKey(activeRecordId)) {
            TransferRecord record = system.getActiveRecords().get(activeRecordId);
            system.completeTransfer(activeRecordId);
            activeList.removeIf(s -> s.startsWith(activeRecordId));
            completedList.add(0, record.getRecordId() + " | " + record.getPatient().getName()
                    + " → " + record.getDestinationHospital().getName() + " ✓");
            activeRecordId = null;
            selectedLat = null;
            selectedLon = null;
            selectedSourceHospital = null;
            showAllHospitalsOnMap();
            fillHospitalCatalog();
            showStatus("Hasta hastaneye bırakıldı. Transfer tamamlandı.", false);
            lblSelectedLocation.setText("Ev: Haritada yeni vaka için tıklayın");
            lblSourceHospital.setText("Ev seçilince en yakın hastane atanır");
            mapService.enableMapClick(true);
        }
    }

    @FXML
    private void onCompleteFirst() {
        if (activeRecordId != null && system.getActiveRecords().containsKey(activeRecordId)) {
            onAmbulanceArrived();
            return;
        }
        if (system.getActiveRecords().isEmpty()) {
            showStatus("Aktif transfer yok.", true);
            return;
        }
        String id = system.getActiveRecords().keySet().iterator().next();
        activeRecordId = id;
        onAmbulanceArrived();
    }

    private void updateRecommendedList(List<Map.Entry<Hospital, Double>> ranked, Hospital best) {
        recommendedList.clear();
        if (ranked.isEmpty()) {
            for (Hospital h : system.getHospitals()) {
                if (selectedSourceHospital != null && h.equals(selectedSourceHospital)) continue;
                recommendedList.add(formatHospitalLine(h, 0, false));
            }
            return;
        }
        int i = 0;
        for (Map.Entry<Hospital, Double> e : ranked) {
            i++;
            recommendedList.add(formatHospitalLine(e.getKey(), e.getValue(), e.getKey().equals(best)));
        }
    }

    private String formatHospitalLine(Hospital h, double score, boolean isBest) {
        String prefix = isBest ? "★ " : "  ";
        String scoreStr = score >= 0 ? String.format("%.0f puan", score) : "—";
        return String.format("%s%s | %s, İstanbul | %d/%d yatak | %s",
                prefix, h.getName(), h.getDistrict(),
                h.getAvailableBeds(), h.getTotalBeds(), scoreStr);
    }

    private void updateActiveAndCompleted() {
        activeList.clear();
        system.getActiveRecords().values().forEach(r -> activeList.add(r.toString()));
        completedList.clear();
        system.getTransferRecords().stream()
                .filter(r -> r.getStatus().name().equals("COMPLETED"))
                .forEach(r -> completedList.add(
                        r.getRecordId() + " | " + r.getPatient().getName()
                                + " → " + r.getDestinationHospital().getName()));
    }

    private void updateGraphInfo() {
        lblGraphInfo.setText(system.getHospitals().size() + " hastane | İstanbul");
    }

    private void showStatus(String msg, boolean error) {
        lblStatus.setText(msg);
        lblStatus.setTextFill(error ? Color.web("#c62828") : Color.web("#1b5e20"));
    }
}
