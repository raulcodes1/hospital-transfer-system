module com.example.hospitaltransfersystem {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;

    opens com.example.hospitaltransfersystem to javafx.fxml;
    exports com.example.hospitaltransfersystem;
}