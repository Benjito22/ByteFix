module com.example.serviciobytefix {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.serviciobytefix to javafx.fxml;
    opens com.example.serviciobytefix.controller to javafx.fxml;
    opens com.example.serviciobytefix.model to javafx.base;

    exports com.example.serviciobytefix;
    exports com.example.serviciobytefix.controller;
    exports com.example.serviciobytefix.model;
}