package com.example.examencartridge.model;

import java.time.LocalDate;

public class JuegoRetro extends Videojuego {

    private String sistemaOriginal;       // NES, SNES, N64, PS1 o GBA
    private int anioLanzamientoOriginal;  // 1975 a 2005

    public JuegoRetro() {
        super();
    }

    public JuegoRetro(String codigo, String titulo, LocalDate fechaLanzamiento,
                      String desarrollador, String plataforma, int tiempoJuego,
                      int valoracion, String estado, String sistemaOriginal,
                      int anioLanzamientoOriginal) {
        super(codigo, titulo, fechaLanzamiento, desarrollador, plataforma, tiempoJuego, valoracion, estado);
        this.sistemaOriginal = sistemaOriginal;
        this.anioLanzamientoOriginal = anioLanzamientoOriginal;
    }

    public String getSistemaOriginal() {
        return sistemaOriginal;
    }

    public void setSistemaOriginal(String sistemaOriginal) {
        this.sistemaOriginal = sistemaOriginal;
    }

    public int getAnioLanzamientoOriginal() {
        return anioLanzamientoOriginal;
    }

    public void setAnioLanzamientoOriginal(int anioLanzamientoOriginal) {
        this.anioLanzamientoOriginal = anioLanzamientoOriginal;
    }

    @Override
    public double calcularValorEstimado() {
        if (anioLanzamientoOriginal <= 2000) {
            return 10.0;
        }
        return 15.0; // Para lanzamientos entre 2001 y 2005
    }

    @Override
    public String obtenerDetalleLicencia() {
        return String.format("%s [%s] | Plataforma: %s | Licencia: Clásico emulado (Original de %s, año %d) | Estado: %s",
                titulo, codigo, plataforma, sistemaOriginal, anioLanzamientoOriginal, estado);
    }
}