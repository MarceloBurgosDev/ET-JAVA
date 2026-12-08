module com.proyect.etjava {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.proyect to javafx.fxml;
    exports com.proyect;
}