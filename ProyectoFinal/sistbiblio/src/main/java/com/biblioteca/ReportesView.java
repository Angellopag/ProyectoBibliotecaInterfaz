package com.biblioteca;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class ReportesView {

    private final String DASH_URL = "http://localhost:8050"; // La URL principal de Python

    public void mostrar(Stage stage) {
        BorderPane root = new BorderPane();

        // Barra superior
        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(10));
        
        Label titulo = new Label("Reportes");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnVolver = new Button("Pagina Principal");
        btnVolver.setPrefWidth(150);
        btnVolver.setOnAction(e -> new BibliotecaView().mostrar(stage));
        
        topBar.getChildren().addAll(titulo, spacer, btnVolver);

        // Web View
        WebView browser = new WebView();
        browser.getEngine().load(DASH_URL);
        

        root.setTop(topBar);
        root.setCenter(browser);

        Scene scene = new Scene(root, 1200, 800);
        stage.setTitle("Reportes Dinámicos - Dash & Python");
        stage.setScene(scene);
    }
}