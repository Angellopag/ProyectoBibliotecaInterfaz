package com.biblioteca;

public class Prestamo {
    private String idPrestamo;
    private String tituloLibro;
    private String nombreUsuario;
    private String fechaDevolucion;

    public Prestamo(String id, String libro, String usuario, String fecha) {
        this.idPrestamo = id;
        this.tituloLibro = libro;
        this.nombreUsuario = usuario;
        this.fechaDevolucion = fecha;
    }

    public String getIdPrestamo() { return idPrestamo; }
    public String getTituloLibro() { return tituloLibro; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getFechaDevolucion() { return fechaDevolucion; }
}