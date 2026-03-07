package com.biblioteca;

public class Prestamo {
    private String idPrestamo;
    private String tituloLibro;
    private String nombreUsuario;
    private String fechaDevolucion;

    // Constructor vacío para Jackson
    public Prestamo() {}

    public Prestamo(String idPrestamo, String tituloLibro, String nombreUsuario, String fechaDevolucion) {
        this.idPrestamo = idPrestamo;
        this.tituloLibro = tituloLibro;
        this.nombreUsuario = nombreUsuario;
        this.fechaDevolucion = fechaDevolucion;
    }

    // Getters y Setters
    public String getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(String idPrestamo) { this.idPrestamo = idPrestamo; }
    public String getTituloLibro() { return tituloLibro; }
    public void setTituloLibro(String tituloLibro) { this.tituloLibro = tituloLibro; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(String fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
}