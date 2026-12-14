module com.example.examencartridge {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    opens com.example.examencartridge to javafx.fxml;
    opens com.example.examencartridge.controller to javafx.fxml;
    opens com.example.examencartridge.model to javafx.base;

    exports com.example.examencartridge;
}