package com.biblioteca;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BibliotecaView {

    private BorderPane root = new BorderPane();
    private TextField txtBusqueda = new TextField();
    
    // Listas y Tablas
    private TableView<Libro> tablaLibros = new TableView<>();
    private ObservableList<Libro> datosLibros = FXCollections.observableArrayList();

    private TableView<Usuario> tablaUsuarios = new TableView<>();
    private ObservableList<Usuario> datosUsuarios = FXCollections.observableArrayList();

    private TableView<Prestamo> tablaPrestamos = new TableView<>();
    private ObservableList<Prestamo> datosPrestamos = FXCollections.observableArrayList();

    public void mostrar(Stage stage) {
        // --- BARRA SUPERIOR ---
        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(15));

        txtBusqueda.setPromptText("Buscar libro o autor");
        txtBusqueda.setPrefWidth(400);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnReportes = new Button("Reportes");
        

        Button btnSalir = new Button("Cerrar Sesión");
        btnSalir.setOnAction(e -> new LoginView().mostrar(stage));

        btnReportes.setOnAction(e -> new ReportesView().mostrar(stage));

        topBar.getChildren().addAll(txtBusqueda, spacer, btnReportes, btnSalir);

        // --- BARRA LATERAL ---
        VBox sideBar = new VBox(10);
        sideBar.setPadding(new Insets(20));
        sideBar.setPrefWidth(150);

        Button btnLibros = new Button("Libros");
        Button btnPrestamos = new Button("Préstamos");
        Button btnUsuarios = new Button("Usuarios");
        
        btnLibros.setMaxWidth(Double.MAX_VALUE);
        btnPrestamos.setMaxWidth(Double.MAX_VALUE);
        btnUsuarios.setMaxWidth(Double.MAX_VALUE);

        btnLibros.setOnAction(e -> mostrarSeccionLibros());
        btnPrestamos.setOnAction(e -> mostrarSeccionPrestamos());
        btnUsuarios.setOnAction(e -> mostrarSeccionUsuarios());

        sideBar.getChildren().addAll(new Label("MENÚ"), btnLibros, btnPrestamos, btnUsuarios);

        // --- INICIALIZACIÓN ---
        configurarTablas();
        
        // Intentar cargar datos desde el servidor al iniciar
        cargarDatosDesdeServer(); 

        // --- LÓGICA DE BÚSQUEDA (Solo Libros) ---
        FilteredList<Libro> filteredData = new FilteredList<>(datosLibros, p -> true);
        txtBusqueda.textProperty().addListener((obs, old, newValue) -> {
            filteredData.setPredicate(libro -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String filter = newValue.toLowerCase();
                return libro.getTitulo().toLowerCase().contains(filter) || 
                       libro.getAutor().toLowerCase().contains(filter);
            });
        });
        tablaLibros.setItems(filteredData);

        root.setTop(topBar);
        root.setLeft(sideBar);
        mostrarSeccionLibros(); 

        Scene scene = new Scene(root, 1000, 600);
        stage.setTitle("Sistema de Biblioteca - Conectado a Spring Boot");
        stage.setScene(scene);
    }

    private void configurarTablas() {
        // Configurar Columnas Libros
        TableColumn<Libro, String> colIdL = new TableColumn<>("ID");
        colIdL.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Libro, String> colTitL = new TableColumn<>("Título");
        colTitL.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        TableColumn<Libro, String> colAutL = new TableColumn<>("Autor");
        colAutL.setCellValueFactory(new PropertyValueFactory<>("autor"));
        tablaLibros.getColumns().setAll(colIdL, colTitL, colAutL);

        // Configurar Columnas Usuarios
        TableColumn<Usuario, String> colIdU = new TableColumn<>("ID");
        colIdU.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Usuario, String> colNomU = new TableColumn<>("Nombre");
        colNomU.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        TableColumn<Usuario, String> colCorU = new TableColumn<>("Correo");
        colCorU.setCellValueFactory(new PropertyValueFactory<>("correo"));
        tablaUsuarios.getColumns().setAll(colIdU, colNomU, colCorU);
        tablaUsuarios.setItems(datosUsuarios);

        // Configurar Columnas Préstamos
        TableColumn<Prestamo, String> colIdP = new TableColumn<>("ID");
        colIdP.setCellValueFactory(new PropertyValueFactory<>("idPrestamo"));
        TableColumn<Prestamo, String> colLibP = new TableColumn<>("Libro");
        colLibP.setCellValueFactory(new PropertyValueFactory<>("tituloLibro"));
        TableColumn<Prestamo, String> colUsuP = new TableColumn<>("Usuario");
        colUsuP.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
        TableColumn<Prestamo, String> colFecP = new TableColumn<>("Entrega");
        colFecP.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucion"));
        tablaPrestamos.getColumns().setAll(colIdP, colLibP, colUsuP, colFecP);
        tablaPrestamos.setItems(datosPrestamos);
    }

    private void mostrarSeccionLibros() {
        txtBusqueda.setDisable(false);
        root.setCenter(new VBox(10, new Label("Catálogo de Libros"), tablaLibros));
    }

    private void mostrarSeccionUsuarios() {
        txtBusqueda.setDisable(true);
        root.setCenter(new VBox(10, new Label("Gestión de Usuarios"), tablaUsuarios));
    }

    private void mostrarSeccionPrestamos() {
        txtBusqueda.setDisable(true);
        root.setCenter(new VBox(10, new Label("Registro de Préstamos"), tablaPrestamos));
    }

    // --- MÉTODOS DE CONEXIÓN REAL ---

    private void cargarDatosDesdeServer() {
        // Ejemplo de cómo llamarías a la lista de libros
        solicitarDatosAlServer("/libros", "libros");
        solicitarDatosAlServer("/usuarios", "usuarios");
        solicitarDatosAlServer("/prestamos", "prestamos");
    }

    private void solicitarDatosAlServer(String endpoint, String tipo) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiClient.BASE_URL + endpoint))
                    .GET()
                    .build();

            // Esto es una petición asíncrona para no congelar la ventana
            ApiClient.getClient().sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(HttpResponse::body)
                    .thenAccept(json -> {
                        // AQUÍ ES DONDE TÚ O TU COMPAÑERA CONVERTIRÁN EL JSON A LA LISTA
                        // Por ahora solo imprimimos en consola que llegó la info
                        System.out.println("Datos recibidos de " + tipo + ": " + json);
                    });
        } catch (Exception e) {
            System.err.println("Error al conectar con el servidor para " + tipo);
        }
    }
}