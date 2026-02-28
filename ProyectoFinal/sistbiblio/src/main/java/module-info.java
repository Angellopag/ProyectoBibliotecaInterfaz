module com.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.net.http;
    
    requires javafx.web;

    opens com.biblioteca to javafx.base, javafx.fxml, javafx.web;
    exports com.biblioteca;
}