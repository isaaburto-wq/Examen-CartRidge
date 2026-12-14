package com.example.examencartridge.model;

import java.time.LocalDate;

public class JuegoComprado extends Videojuego {

    private double tamanoDisco; // > 0 y hasta 500 GB
    private String edicion;     // Estándar o Deluxe

    public JuegoComprado() {
        super();
    }

    public JuegoComprado(String codigo, String titulo, LocalDate fechaLanzamiento,
                         String desarrollador, String plataforma, int tiempoJuego,
                         int valoracion, String estado, double tamanoDisco, String edicion) {
        super(codigo, titulo, fechaLanzamiento, desarrollador, plataforma, tiempoJuego, valoracion, estado);
        this.tamanoDisco = tamanoDisco;
        this.edicion = edicion;
    }

    public double getTamanoDisco() {
        return tamanoDisco;
    }

    public void setTamanoDisco(double tamanoDisco) {
        this.tamanoDisco = tamanoDisco;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    @Override
    public double calcularValorEstimado() {
        double valor = 25.0;
        if (tamanoDisco > 50.0) {
            valor += 5.0;
        }
        if ("Deluxe".equalsIgnoreCase(edicion)) {
            valor += 8.0;
        }
        return valor;
    }

    @Override
    public String obtenerDetalleLicencia() {
        return String.format("%s [%s] | Plataforma: %s | Licencia: Compra digital permanente (Edición %s, %.1f GB) | Estado: %s",
                titulo, codigo, plataforma, edicion, tamanoDisco, estado);
    }
}