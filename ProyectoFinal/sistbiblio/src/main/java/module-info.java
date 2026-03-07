module com.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.net.http;
    
    requires javafx.web;
    requires com.fasterxml.jackson.databind;

    opens com.biblioteca to com.fasterxml.jackson.databind, javafx.base, javafx.fxml;
    exports com.biblioteca;
}