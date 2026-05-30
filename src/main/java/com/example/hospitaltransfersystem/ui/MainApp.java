package com.example.hospitaltransfersystem.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX uygulama giriş noktası.
 * main.fxml'i yükler, TransferController'ı bağlar.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/main.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1280, 800);
        var css = getClass().getResource("/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        primaryStage.setTitle("Hastane Arası Hasta Transfer Sistemi — İstanbul");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(750);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
