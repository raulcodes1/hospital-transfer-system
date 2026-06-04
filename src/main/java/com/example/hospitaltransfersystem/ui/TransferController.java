package com.example.hospitaltransfersystem.ui;



import com.example.hospitaltransfersystem.enums.HospitalSpecialty;

import com.example.hospitaltransfersystem.enums.UrgencyLevel;

import com.example.hospitaltransfersystem.model.*;

import com.example.hospitaltransfersystem.system.TransferSystem;

import javafx.animation.*;

import javafx.collections.FXCollections;

import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.fxml.Initializable;

import javafx.scene.canvas.Canvas;

import javafx.scene.control.*;

import javafx.scene.layout.Region;

import javafx.scene.layout.StackPane;

import javafx.scene.paint.Color;

import java.net.URL;

import java.util.*;



public class TransferController implements Initializable {



    private static final double LIST_ROW_HEIGHT = 26.0;



    @FXML private StackPane mapPane;

    @FXML private Canvas mapCanvas;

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

    @FXML private Label lblTraffic;

    @FXML private Label lblGraphInfo;

    @FXML private Label lblBestHospital;

    @FXML private Label lblSelectedLocation;

    @FXML private Label lblSourceHospital;

    @FXML private Label lblHospitalInfo;

    @FXML private Slider sliderTraffic;



    private TransferSystem system;

    private IstanbulMapCanvas map;

    private String activeRecordId;



    private final ObservableList<String> recommendedList = FXCollections.observableArrayList();

    private final ObservableList<String> activeList = FXCollections.observableArrayList();

    private final ObservableList<String> completedList = FXCollections.observableArrayList();



    @Override

    public void initialize(URL url, ResourceBundle rb) {

        system = new TransferSystem();



        bindMapCanvasToPane();



        map = new IstanbulMapCanvas(mapCanvas, system);

        map.setOnLocationSelected(this::onMapLocationSelected);

        map.setOnHospitalClicked(this::onHospitalClicked);

        map.setOnAnimationComplete(this::onAmbulanceArrived);



        setupComboBoxes();

        lvRecommended.setItems(recommendedList);

        lvActive.setItems(activeList);

        lvCompleted.setItems(completedList);

        lvRecommended.setFixedCellSize(LIST_ROW_HEIGHT);



        sliderTraffic.valueProperty().addListener((obs, o, n) -> applyTraffic(n.doubleValue()));



        applyTraffic(1.0);

        updateGraphInfo();

        refreshHospitalList();

        map.showAllHospitals(new ArrayList<>(system.getHospitals()));



        Timeline refresh = new Timeline(new KeyFrame(

                javafx.util.Duration.seconds(3), e -> updateActiveAndCompleted()));

        refresh.setCycleCount(Animation.INDEFINITE);

        refresh.play();

    }



    private void bindMapCanvasToPane() {

        Region layoutShim = new Region();

        layoutShim.setMinSize(0, 0);

        layoutShim.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        mapPane.getChildren().setAll(layoutShim, mapCanvas);



        mapCanvas.setManaged(false);

        Runnable syncSize = () -> {

            double w = mapPane.getWidth();

            double h = mapPane.getHeight();

            if (w > 0 && h > 0) {

                mapCanvas.setWidth(w);

                mapCanvas.setHeight(h);

            }

        };

        mapPane.widthProperty().addListener((o, a, b) -> syncSize.run());

        mapPane.heightProperty().addListener((o, a, b) -> syncSize.run());

        mapPane.layoutBoundsProperty().addListener((o, a, b) -> syncSize.run());

    }



    private void applyTraffic(double multiplier) {

        system.setTrafficMultiplier(multiplier);

        map.setTrafficMultiplier(multiplier);

        lblTraffic.setText(formatTrafficLabel(multiplier));

    }



    private static String formatTrafficLabel(double m) {

        if (m < 0.85) return String.format("%.1fx — az trafik", m);

        if (m <= 1.15) return String.format("%.1fx — normal", m);

        if (m <= 2.0) return String.format("%.1fx — yoğun", m);

        return String.format("%.1fx — çok yoğun", m);

    }



    private void setupComboBoxes() {

        cbSpecialty.setItems(FXCollections.observableArrayList(HospitalSpecialty.values()));

        cbUrgency.setItems(FXCollections.observableArrayList(UrgencyLevel.values()));

        cbBloodType.setItems(FXCollections.observableArrayList(

                "A+","A-","B+","B-","O+","O-","AB+","AB-"));

        cbUrgency.getSelectionModel().selectFirst();

        cbSpecialty.getSelectionModel().selectFirst();

        cbBloodType.getSelectionModel().selectFirst();

    }



    private void refreshHospitalList() {

        recommendedList.clear();

        for (Hospital h : system.getHospitals()) {

            recommendedList.add(formatHospitalLine(h, false, false));

        }

        resizeHospitalList();

    }



    private void resizeHospitalList() {

        int rows = Math.max(1, recommendedList.size());

        double height = rows * LIST_ROW_HEIGHT + 6;

        lvRecommended.setPrefHeight(height);

        lvRecommended.setMinHeight(height);

        lvRecommended.setMaxHeight(height);

    }



    private void onHospitalClicked(Hospital h) {

        lblHospitalInfo.setText(String.format(

                "Hastane: %s | %s, İstanbul | %d/%d yatak",

                h.getName(), h.getDistrict(), h.getAvailableBeds(), h.getTotalBeds()));

    }



    private void onMapLocationSelected(double lat, double lon) {

        TransferUnit nearestAmb = system.findNearestAvailableAmbulance(lat, lon);

        Hospital nearestHosp = system.findNearestHospitalWithCapacity(lat, lon);



        lblSelectedLocation.setText(String.format("Ev seçildi ✓ (%.4f, %.4f)", lat, lon));



        if (nearestAmb != null) {

            lblSourceHospital.setText(String.format(

                    "Ambulans: %s — %s (eve en yakın müsait)",

                    nearestAmb.getPlateNumber(),

                    nearestAmb.getCurrentLocation().getName()));

        } else {

            lblSourceHospital.setText("Müsait ambulans yok!");

        }



        if (nearestHosp != null) {

            lblBestHospital.setText("★ Hedef: " + nearestHosp.getName()

                    + " — " + nearestHosp.getDistrict() + " (eve en yakın)");

            map.setNearestHospitalPreview(nearestHosp);

        } else {

            lblBestHospital.setText("Yakında boş yatak yok");

        }



        showStatus("Ev kaydedildi. Ambulans Çağır ile transfer başlar.", false);

    }



    @FXML

    private void onCallAmbulance() {

        if (!map.hasHome()) {

            showStatus("Haritada boş bir alana tıklayarak evi seçin!", true);

            return;

        }



        double lat = map.getHomeLat();

        double lon = map.getHomeLon();



        String name = tfPatientName.getText().trim();

        String ageStr = tfAge.getText().trim();

        if (name.isEmpty() || ageStr.isEmpty()) {

            showStatus("Hasta adı ve yaş zorunludur!", true);

            return;

        }



        TransferUnit unit = system.findNearestAvailableAmbulance(lat, lon);

        if (unit == null) {

            showStatus("Müsait ambulans bulunamadı!", true);

            return;

        }



        Hospital destination = system.findNearestHospitalWithCapacity(lat, lon);

        if (destination == null) {

            showStatus("Yakında boş yataklı hastane yok!", true);

            return;

        }



        try {

            int age = Integer.parseInt(ageStr);

            String districtLabel = String.format("İstanbul (%.4f, %.4f)", lat, lon);



            Patient patient = system.registerPatient(

                    name, age, cbBloodType.getValue(), cbSpecialty.getValue(),

                    cbUrgency.getValue(), tfCondition.getText().trim(),

                    unit.getCurrentLocation(), lat, lon, districtLabel);



            map.setDestinationHospital(destination);

            refreshHospitalList();

            highlightNearestInList(destination);



            TransferRecord record = system.dispatchAmbulance(patient);

            if (record == null) {

                showStatus("Transfer başlatılamadı!", true);

                return;

            }



            activeRecordId = record.getRecordId();

            activeList.add(0, record.toString() + String.format(" | %.1f km", record.getTotalDistanceKm()));



            map.setRoute(record.getGeoRoute());

            double traffic = system.getTrafficMultiplier();

            int baseDuration = Math.max(35000, (int) (record.getTotalDistanceKm() * 1800));

            int duration = (int) (baseDuration * traffic);

            map.animateAmbulance(record.getGeoRoute(), duration);



            showStatus(String.format(

                    "🚑 %s → ev → %s (%.1f km, trafik %.1fx)",

                    unit.getPlateNumber(),

                    destination.getName(),

                    record.getTotalDistanceKm(),

                    traffic), false);



            tfPatientName.clear();

            tfAge.clear();

            tfCondition.clear();



        } catch (NumberFormatException e) {

            showStatus("Yaş geçerli bir sayı olmalıdır!", true);

        }

    }



    private void highlightNearestInList(Hospital dest) {

        for (int i = 0; i < recommendedList.size(); i++) {

            Hospital h = system.getHospitals().get(i);

            if (h.equals(dest)) {

                recommendedList.set(i, "★ " + formatHospitalLine(h, true, true));

            }

        }

    }



    private void onAmbulanceArrived() {

        if (activeRecordId == null || !system.getActiveRecords().containsKey(activeRecordId)) return;



        TransferRecord record = system.getActiveRecords().get(activeRecordId);

        system.completeTransfer(activeRecordId);

        activeList.removeIf(s -> s.startsWith(activeRecordId));

        completedList.add(0, record.getRecordId() + " | " + record.getPatient().getName()

                + " → " + record.getDestinationHospital().getName() + " ✓");

        activeRecordId = null;



        map.clearHome();

        map.showAllHospitals(new ArrayList<>(system.getHospitals()));

        refreshHospitalList();



        lblSelectedLocation.setText("Ev: Haritada boş alana tıklayın");

        lblSourceHospital.setText("Ev seçilince en yakın ambulans atanır");

        lblBestHospital.setText("");

        showStatus("Hasta hastaneye bırakıldı.", false);

    }



    private String formatHospitalLine(Hospital h, boolean isNearest, boolean isDest) {

        String mark = isDest ? "★ " : "   ";

        String tag = isNearest ? " [en yakın]" : "";

        return String.format("%s%s | %s | %d/%d yatak%s",

                mark, h.getName(), h.getDistrict(),

                h.getAvailableBeds(), h.getTotalBeds(), tag);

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

        lblGraphInfo.setText(system.getHospitals().size() + " hastane | "

                + system.getTransferUnits().size() + " ambulans");

    }



    private void showStatus(String msg, boolean error) {

        lblStatus.setText(msg);

        lblStatus.setTextFill(error ? Color.web("#ef5350") : Color.web("#81c784"));

    }

}


