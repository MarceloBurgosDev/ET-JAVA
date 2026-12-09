module com.proyect.etjava {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.proyect.app to javafx.fxml;
    opens com.proyect.controller to javafx.fxml;

    exports com.proyect.app;
}