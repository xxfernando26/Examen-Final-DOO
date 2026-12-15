module com.example.doctortecno {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.doctortecno to javafx.fxml;
    opens com.example.doctortecno.controller to javafx.fxml;
    exports com.example.doctortecno;
}