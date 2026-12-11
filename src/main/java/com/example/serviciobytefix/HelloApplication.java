package com.example.serviciobytefix;

import com.example.serviciobytefix.database.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        if (!DatabaseConnection.probarConexion()) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de conexión");
            alerta.setHeaderText("No se pudo conectar a MySQL (base de datos 'bytefix')");
            alerta.setContentText("Verifica que MySQL esté iniciado, que el script bytefix_mysql.sql "
                    + "se haya ejecutado y que el usuario/clave en DatabaseConnection sean correctos.");
            alerta.showAndWait();
        }

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("ByteFix — Servicio Técnico");
        stage.setScene(scene);
        stage.show();
    }
}