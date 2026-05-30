module com.example.hospitaltransfersystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.web;
    requires jdk.jsobject;

    exports com.example.hospitaltransfersystem;

    opens com.example.hospitaltransfersystem to javafx.fxml;
    opens com.example.hospitaltransfersystem.ui to javafx.fxml, javafx.graphics;
}
