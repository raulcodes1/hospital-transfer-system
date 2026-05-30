package com.example.hospitaltransfersystem.ui;

import com.example.hospitaltransfersystem.model.GeoPoint;
import com.example.hospitaltransfersystem.model.Hospital;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.BiConsumer;

public class MapService {

    private final WebEngine engine;
    private boolean mapReady;
    private Runnable pendingAction;
    private BiConsumer<Double, Double> locationCallback;
    private Runnable ambulanceArrivedCallback;

    private volatile double lastLat = Double.NaN;
    private volatile double lastLng = Double.NaN;

    public MapService(WebView webView) {
        this.engine = webView.getEngine();
        engine.setJavaScriptEnabled(true);

        webView.widthProperty().addListener((o, a, b) -> invalidateSize());
        webView.heightProperty().addListener((o, a, b) -> invalidateSize());

        engine.getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaBridge", new JsBridge());
                String key = escJs(loadApiKey());
                Platform.runLater(() -> engine.executeScript("bootstrapMap('" + key + "')"));
            }
        });

        URL mapUrl = getClass().getResource("/map/istanbul-map.html");
        if (mapUrl != null) {
            engine.load(mapUrl.toExternalForm());
        }
    }

    public void setOnLocationSelected(BiConsumer<Double, Double> callback) {
        this.locationCallback = callback;
    }

    public void setOnAmbulanceArrived(Runnable callback) {
        this.ambulanceArrivedCallback = callback;
    }

    public boolean hasMapSelection() {
        return !Double.isNaN(lastLat) && !Double.isNaN(lastLng);
    }

    public double getLastLat() { return lastLat; }
    public double getLastLng() { return lastLng; }

    public void invalidateSize() {
        whenReady(() -> exec("invalidateMapSize()"));
    }

    public void showHospitals(List<Hospital> hospitals,
                              List<Map.Entry<Hospital, Double>> ranked,
                              Hospital best) {
        whenReady(() -> {
            exec("clearRoutes()");
            String json = hospitalsToJson(hospitals, ranked);
            exec("showAllHospitals('" + escJs(json) + "')");
            if (best != null) {
                exec(String.format("highlightBestHospital(%f, %f, '%s')",
                        best.getLatitude(), best.getLongitude(), escJs(best.getName())));
            }
        });
    }

    public void showInitialHospitals(List<Hospital> hospitals) {
        whenReady(() -> {
            exec("clearRoutes()");
            exec("setClickMode(true)");
            String json = hospitalsToJson(hospitals, List.of());
            exec("showAllHospitals('" + escJs(json) + "')");
        });
    }

    public void showPatientHome(double lat, double lon, String name) {
        whenReady(() -> exec(String.format(
                "showPatientHome(%f, %f, '%s')", lat, lon, escJs(name))));
    }

    public void drawRoute(List<GeoPoint> route) {
        whenReady(() -> exec("drawRoute('" + escJs(geoPointsToJson(route)) + "')"));
    }

    public void animateAmbulance(List<GeoPoint> route, int durationMs) {
        whenReady(() -> {
            exec("setClickMode(false)");
            exec(String.format("animateAmbulance('%s', %d)",
                    escJs(geoPointsToJson(route)), durationMs));
        });
    }

    public void enableMapClick(boolean enabled) {
        whenReady(() -> exec("setClickMode(" + enabled + ")"));
    }

    private String loadApiKey() {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/maps.properties")) {
            if (in != null) props.load(in);
        } catch (Exception ignored) {}
        return props.getProperty("google.maps.api.key", "").trim();
    }

    private void whenReady(Runnable action) {
        if (mapReady) Platform.runLater(action);
        else pendingAction = action;
    }

    private String hospitalsToJson(List<Hospital> hospitals,
                                   List<Map.Entry<Hospital, Double>> ranked) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < hospitals.size(); i++) {
            Hospital h = hospitals.get(i);
            boolean suitable = ranked.stream().anyMatch(e -> e.getKey().equals(h));
            int rank = -1;
            for (int r = 0; r < ranked.size(); r++) {
                if (ranked.get(r).getKey().equals(h)) {
                    rank = r + 1;
                    break;
                }
            }
            if (i > 0) json.append(',');
            json.append(String.format(
                    "{\"name\":\"%s\",\"lat\":%.6f,\"lng\":%.6f,\"district\":\"%s\","
                            + "\"suitable\":%b,\"rank\":%d,\"beds\":\"%d/%d\"}",
                    esc(h.getName()), h.getLatitude(), h.getLongitude(),
                    esc(h.getDistrict()), suitable, rank,
                    h.getAvailableBeds(), h.getTotalBeds()));
        }
        json.append(']');
        return json.toString();
    }

    private String geoPointsToJson(List<GeoPoint> points) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < points.size(); i++) {
            GeoPoint p = points.get(i);
            if (i > 0) sb.append(',');
            sb.append(String.format(
                    "{\"lat\":%.6f,\"lng\":%.6f,\"type\":\"%s\"}",
                    p.latitude(), p.longitude(), p.type().name()));
        }
        sb.append(']');
        return sb.toString();
    }

    private void exec(String js) {
        Platform.runLater(() -> {
            try {
                engine.executeScript(js);
            } catch (Exception ignored) {}
        });
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String escJs(String s) {
        return s.replace("\\", "\\\\").replace("'", "\\'");
    }

    public class JsBridge {
        @SuppressWarnings("unused")
        public void onMapReady() {
            Platform.runLater(() -> {
                mapReady = true;
                exec("invalidateMapSize()");
                if (pendingAction != null) {
                    pendingAction.run();
                    pendingAction = null;
                }
            });
        }

        /** WebView güvenilir köprü: koordinatlar String olarak gelir */
        @SuppressWarnings("unused")
        public void onMapClick(String latStr, String lngStr) {
            try {
                double lat = Double.parseDouble(latStr.replace(',', '.'));
                double lng = Double.parseDouble(lngStr.replace(',', '.'));
                lastLat = lat;
                lastLng = lng;
                Platform.runLater(() -> {
                    if (locationCallback != null) {
                        locationCallback.accept(lat, lng);
                    }
                });
            } catch (NumberFormatException ignored) {}
        }

        @SuppressWarnings("unused")
        public void onAmbulanceArrived() {
            Platform.runLater(() -> {
                if (ambulanceArrivedCallback != null) {
                    ambulanceArrivedCallback.run();
                }
            });
        }
    }
}
