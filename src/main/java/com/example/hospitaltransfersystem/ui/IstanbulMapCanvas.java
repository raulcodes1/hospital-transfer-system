package com.example.hospitaltransfersystem.ui;

import com.example.hospitaltransfersystem.model.GeoPoint;
import com.example.hospitaltransfersystem.model.Hospital;
import com.example.hospitaltransfersystem.model.TransferUnit;
import com.example.hospitaltransfersystem.system.TransferSystem;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class IstanbulMapCanvas {

    private static final double MIN_LAT = 40.85, MAX_LAT = 41.20;
    private static final double MIN_LON = 28.70, MAX_LON = 29.30;
    private static final double HIT_RADIUS = 16;
    private static final double JITTER_LAT = 0.010;
    private static final double JITTER_LON = 0.014;

    private final Canvas canvas;
    private final GraphicsContext gc;
    private final TransferSystem system;
    private final Map<String, double[]> visualJitter = new HashMap<>();

    private BiConsumer<Double, Double> onLocationSelected;
    private Consumer<Hospital> onHospitalClicked;
    private Runnable onAnimationComplete;

    private double trafficMultiplier = 1.0;

    private List<Hospital> hospitals = List.of();
    private Hospital selectedHospitalInfo;
    private Hospital destinationHospital;
    private Hospital nearestHospitalPreview;

    private Double homeLat, homeLon;
    private List<GeoPoint> routePoints = List.of();
    private double[] ambulancePos;
    private Timeline animTimeline;

    public IstanbulMapCanvas(Canvas canvas, TransferSystem system) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.system = system;

        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, this::handleClick);
        canvas.widthProperty().addListener((o, a, b) -> redraw());
        canvas.heightProperty().addListener((o, a, b) -> redraw());
    }

    public void setOnLocationSelected(BiConsumer<Double, Double> callback) {
        this.onLocationSelected = callback;
    }

    public void setOnHospitalClicked(Consumer<Hospital> callback) {
        this.onHospitalClicked = callback;
    }

    public void setOnAnimationComplete(Runnable callback) {
        this.onAnimationComplete = callback;
    }

    public void setTrafficMultiplier(double multiplier) {
        this.trafficMultiplier = Math.max(0.5, Math.min(3.0, multiplier));
        redraw();
    }

    public void showAllHospitals(List<Hospital> hospitals) {
        this.hospitals = hospitals;
        this.destinationHospital = null;
        this.nearestHospitalPreview = null;
        redraw();
    }

    public void setNearestHospitalPreview(Hospital h) {
        this.nearestHospitalPreview = h;
        this.destinationHospital = h;
        redraw();
    }

    public void setDestinationHospital(Hospital h) {
        this.destinationHospital = h;
        redraw();
    }

    public boolean hasHome() {
        return homeLat != null && homeLon != null;
    }

    public double getHomeLat() { return homeLat; }
    public double getHomeLon() { return homeLon; }

    public void setRoute(List<GeoPoint> points) {
        this.routePoints = points != null ? points : List.of();
        redraw();
    }

    public void animateAmbulance(List<GeoPoint> points, int durationMs) {
        if (points == null || points.size() < 2) return;
        if (animTimeline != null) animTimeline.stop();

        final int[] step = {0};
        ambulancePos = new double[]{
                toX(points.get(0).latitude(), points.get(0).longitude()),
                toY(points.get(0).latitude(), points.get(0).longitude())
        };

        int steps = points.size();
        long interval = Math.max(80, durationMs / steps);

        animTimeline = new Timeline(new KeyFrame(Duration.millis(interval), e -> {
            step[0]++;
            if (step[0] >= points.size()) {
                animTimeline.stop();
                ambulancePos = null;
                if (onAnimationComplete != null) onAnimationComplete.run();
                redraw();
                return;
            }
            GeoPoint p = points.get(step[0]);
            ambulancePos = new double[]{
                    toX(p.latitude(), p.longitude()),
                    toY(p.latitude(), p.longitude())};
            redraw();
        }));
        animTimeline.setCycleCount(steps);
        animTimeline.play();
    }

    public void clearHome() {
        homeLat = homeLon = null;
        routePoints = List.of();
        ambulancePos = null;
        destinationHospital = null;
        nearestHospitalPreview = null;
        selectedHospitalInfo = null;
        if (animTimeline != null) animTimeline.stop();
        redraw();
    }

    private void handleClick(MouseEvent e) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        Hospital hit = hitTestHospital(e.getX(), e.getY());
        if (hit != null) {
            selectedHospitalInfo = hit;
            redraw();
            if (onHospitalClicked != null) onHospitalClicked.accept(hit);
            return;
        }

        double lon = MIN_LON + (e.getX() - 30) / (w - 60) * (MAX_LON - MIN_LON);
        double lat = MAX_LAT - (e.getY() - 30) / (h - 60) * (MAX_LAT - MIN_LAT);

        homeLat = lat;
        homeLon = lon;
        redraw();

        if (onLocationSelected != null) {
            onLocationSelected.accept(lat, lon);
        }
    }

    private Hospital hitTestHospital(double px, double py) {
        Hospital found = null;
        double best = HIT_RADIUS;
        for (Hospital h : hospitals) {
            double hx = toX(displayLat(h), displayLon(h));
            double hy = toY(displayLat(h), displayLon(h));
            double d = Math.hypot(px - hx, py - hy);
            if (d < best) {
                best = d;
                found = h;
            }
        }
        return found;
    }

    private double displayLat(String entityId, double lat) {
        return lat + jitter(entityId)[0];
    }

    private double displayLon(String entityId, double lon) {
        return lon + jitter(entityId)[1];
    }

    private double displayLat(Hospital h) {
        return displayLat("H-" + h.getId(), h.getLatitude());
    }

    private double displayLon(Hospital h) {
        return displayLon("H-" + h.getId(), h.getLongitude());
    }

    private double displayLat(TransferUnit u) {
        return displayLat("A-" + u.getId(), u.getCurrentLat());
    }

    private double displayLon(TransferUnit u) {
        return displayLon("A-" + u.getId(), u.getCurrentLon());
    }

    private double[] jitter(String key) {
        return visualJitter.computeIfAbsent(key, k -> {
            Random r = new Random(k.hashCode() * 31L + 17L);
            return new double[]{
                    (r.nextDouble() - 0.5) * 2 * JITTER_LAT,
                    (r.nextDouble() - 0.5) * 2 * JITTER_LON
            };
        });
    }

    public void redraw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        gc.clearRect(0, 0, w, h);

        gc.setFill(Color.web("#2a3142"));
        gc.fillRect(0, 0, w, h);
        gc.setFill(Color.web("#343b4a"));
        gc.fillRect(30, 30, w - 60, h - 60);
        gc.setStroke(Color.web("#4a5568"));
        gc.setLineWidth(2);
        gc.strokeRect(30, 30, w - 60, h - 60);

        drawNetworkEdges();
        drawRoute();

        for (Hospital hosp : hospitals) {
            drawHospital(hosp);
        }

        drawAllAmbulances();

        if (homeLat != null && homeLon != null) {
            double hx = toX(homeLat, homeLon);
            double hy = toY(homeLat, homeLon);
            gc.setFill(Color.web("#d32f2f", 0.3));
            gc.fillOval(hx - 20, hy - 20, 40, 40);
            gc.setFill(Color.web("#d32f2f"));
            gc.fillOval(hx - 11, hy - 11, 22, 22);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(3);
            gc.strokeOval(hx - 11, hy - 11, 22, 22);
            gc.setFill(Color.WHITE);
            gc.setFont(font(10));
            gc.fillText("EV", hx - 8, hy + 4);
        }

        if (ambulancePos != null) {
            drawAmbulanceIcon(ambulancePos[0], ambulancePos[1], true);
        }
    }

    private void drawAllAmbulances() {
        for (TransferUnit unit : system.getTransferUnits()) {
            double x = toX(displayLat(unit), displayLon(unit));
            double y = toY(displayLat(unit), displayLon(unit));
            drawAmbulanceIcon(x, y, unit.isAvailable());

            if (unit.isAvailable()) {
                gc.setFill(Color.web("#ffb74d"));
                gc.setFont(font(9));
                gc.fillText(unit.getPlateNumber(), x - 28, y - 16);
            }
        }
    }

    private void drawAmbulanceIcon(double x, double y, boolean available) {
        Color fill = available ? Color.web("#ff9800") : Color.web("#757575");
        gc.setFill(fill);
        gc.fillRoundRect(x - 14, y - 10, 28, 20, 6, 6);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x - 14, y - 10, 28, 20, 6, 6);
        gc.setFill(Color.WHITE);
        gc.setFont(font(11));
        gc.fillText("A", x - 4, y + 4);
    }

    private void drawNetworkEdges() {
        List<Hospital> hs = system.getHospitals();
        int[][] edges = {
                {0,1},{0,4},{0,6},{1,6},{4,3},{4,7},{6,7},{3,5},{2,5},{5,0},{0,3},
                {4,8},{8,3},{5,9},{9,2},{9,5}
        };
        double t = trafficMultiplier;
        Color edgeColor = t >= 2.0 ? Color.web("#ef5350", 0.55)
                : t >= 1.3 ? Color.web("#ffa726", 0.5)
                : Color.web("#66bb6a", 0.45);
        gc.setStroke(edgeColor);
        gc.setLineWidth(1.0 + (t - 0.5) * 0.6);
        for (int[] e : edges) {
            if (e[0] >= hs.size() || e[1] >= hs.size()) continue;
            Hospital a = hs.get(e[0]), b = hs.get(e[1]);
            gc.strokeLine(toX(displayLat(a), displayLon(a)), toY(displayLat(a), displayLon(a)),
                    toX(displayLat(b), displayLon(b)), toY(displayLat(b), displayLon(b)));
        }
    }

    private void drawRoute() {
        if (routePoints.size() < 2) return;

        int homeIdx = -1;
        for (int i = 0; i < routePoints.size(); i++) {
            if (routePoints.get(i).type() == GeoPoint.PointType.PATIENT_HOME) {
                homeIdx = i;
                break;
            }
        }

        gc.setLineWidth(4);
        if (homeIdx > 0) {
            gc.setStroke(Color.web("#d32f2f"));
            for (int i = 0; i < homeIdx; i++) {
                GeoPoint a = routePoints.get(i), b = routePoints.get(i + 1);
                gc.strokeLine(toX(a.latitude(), a.longitude()), toY(a.latitude(), a.longitude()),
                        toX(b.latitude(), b.longitude()), toY(b.latitude(), b.longitude()));
            }
        }
        gc.setStroke(Color.web("#64b5f6"));
        int start = Math.max(0, homeIdx);
        for (int i = start; i < routePoints.size() - 1; i++) {
            GeoPoint a = routePoints.get(i), b = routePoints.get(i + 1);
            gc.strokeLine(toX(a.latitude(), a.longitude()), toY(a.latitude(), a.longitude()),
                    toX(b.latitude(), b.longitude()), toY(b.latitude(), b.longitude()));
        }
    }

    private void drawHospital(Hospital h) {
        double x = toX(displayLat(h), displayLon(h));
        double y = toY(displayLat(h), displayLon(h));

        boolean isSelected = h.equals(selectedHospitalInfo);
        boolean isDest = h.equals(destinationHospital) || h.equals(nearestHospitalPreview);

        if (isSelected) {
            gc.setStroke(Color.web("#ffeb3b"));
            gc.setLineWidth(3);
            gc.strokeOval(x - 14, y - 14, 28, 28);
        }
        if (isDest) {
            gc.setStroke(Color.web("#66bb6a"));
            gc.setLineWidth(3);
            gc.strokeOval(x - 12, y - 12, 24, 24);
        }

        Color fill = isDest ? Color.web("#2e7d32")
                : h.hasCapacity() ? Color.web("#1565c0") : Color.web("#9e9e9e");

        gc.setFill(fill);
        gc.fillOval(x - 10, y - 10, 20, 20);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeOval(x - 10, y - 10, 20, 20);

        gc.setFill(Color.WHITE);
        gc.setFont(fontBold(10));
        gc.fillText("H", x - 4, y + 4);

        if (isSelected) {
            String shortName = h.getName().length() > 28
                    ? h.getName().substring(0, 26) + "…" : h.getName();
            gc.setFill(Color.web("#3d4a5c"));
            gc.fillRoundRect(x + 12, y - 28, Math.min(220, shortName.length() * 6.5 + 16), 36, 6, 6);
            gc.setStroke(Color.web("#90caf9"));
            gc.strokeRoundRect(x + 12, y - 28, Math.min(220, shortName.length() * 6.5 + 16), 36, 6, 6);
            gc.setFill(Color.web("#e8edf7"));
            gc.setFont(font(10));
            gc.fillText(shortName, x + 18, y - 14);
            gc.fillText(h.getDistrict() + ", İstanbul", x + 18, y - 2);
        }
    }

    private static Font font(double size) {
        return Font.font("Segoe UI", FontWeight.NORMAL, FontPosture.REGULAR, size);
    }

    private static Font fontBold(double size) {
        return Font.font("Segoe UI", FontWeight.BOLD, FontPosture.REGULAR, size);
    }

    private double toX(double lat, double lon) {
        double w = canvas.getWidth();
        return (lon - MIN_LON) / (MAX_LON - MIN_LON) * (w - 60) + 30;
    }

    private double toY(double lat, double lon) {
        double hgt = canvas.getHeight();
        return (1 - (lat - MIN_LAT) / (MAX_LAT - MIN_LAT)) * (hgt - 60) + 30;
    }
}
