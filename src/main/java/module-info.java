module com.proyect.etjava {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jdk.compiler;

    opens com.proyect.app to javafx.fxml;
    opens com.proyect.controller to javafx.fxml;
    opens com.proyect.modules to javafx.base;
    exports com.proyect.app;
}