module com.example.serviciobytefix {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.serviciobytefix to javafx.fxml;
    exports com.example.serviciobytefix;
}