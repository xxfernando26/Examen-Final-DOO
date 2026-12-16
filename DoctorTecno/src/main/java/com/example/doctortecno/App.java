package com.example.doctortecno;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Aplicación JavaFX. Carga la vista principal y la muestra en la ventana.
 * <p>
 * La vista principal debe crearse con Scene Builder en:
 * src/main/resources/com/example/doctortecno/view/main-view.fxml
 */
public class App extends Application {

    /** Ubicación de la vista principal dentro de src/main/resources. */
    private static final String VISTA_PRINCIPAL = "/com/example/doctortecno/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws Exception {
        // Busca la ruta del archivo FXML dentro de la carpeta resources
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        // Carga la interfaz gráfica, asigna título y escena, y muestra la ventana
        Parent root = FXMLLoader.load(vista);
        stage.setTitle("Servicio Técnico DoctorTecno");
        stage.setScene(new Scene(root));
        stage.show();
    }
}