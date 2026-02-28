package com.biblioteca;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private boolean validarUsuario(String user, String pass) {
        // Usuario default
        if (user.equals("admin") && pass.equals("1234")) {
            System.out.println("Acceso concedido: Modo Administrador Local");
            return true; 
        }

        // Spring Boot conexion MODIFICAR
        String urlApi = ApiClient.BASE_URL + "/usuarios/login?user=" + user + "&pass=" + pass;

        try {
            java.net.http.HttpClient client = ApiClient.getClient();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(urlApi))
                    .GET()
                    .build();

            java.net.http.HttpResponse<String> response = client.send(request, 
                    java.net.http.HttpResponse.BodyHandlers.ofString());

            // Si el servidor responde 200, los datos son correctos en la DB REVISAR
            return response.statusCode() == 200;

        } catch (Exception e) {
            // Si el servidor está apagado, avisamos en consola pero no dejamos entrar
            // a menos que sea el admin de arriba
            System.err.println("Servidor Spring Boot no detectado. Intentando con usuario local...");
            return false;
        }
    }

    public void mostrar(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));

        Label titulo = new Label("BIBLIOTECA DANNA");

        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("Uuario");
        txtUsuario.setMaxWidth(250);

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Password");
        txtPass.setMaxWidth(250);

        Button btnEntrar = new Button("Login");
        btnEntrar.setPrefWidth(100);

        btnEntrar.setOnAction(e -> {
            String usuario = txtUsuario.getText().trim();
            String password = txtPass.getText();

            if (usuario.isEmpty() || password.isEmpty()) {
                mostrarAlerta("Campos Requeridos", "Por favor ingresa usuario y contraseña.");
                return;
            }

            // Conexion con spring
            if (validarUsuario(usuario, password)) {
                new BibliotecaView().mostrar(stage);
            } else {
                mostrarAlerta("Error de Acceso", "No se pudo validar con el servidor o credenciales incorrectas.");
            }
        });

        root.getChildren().addAll(titulo, txtUsuario, txtPass, btnEntrar);

        Scene scene = new Scene(root, 500, 600);
        stage.setTitle("Inicio de sesión - Sistema Biblioteca");
        stage.setScene(scene);
        stage.show();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}