package com.example.examencartridge.model;

import java.time.LocalDate;

public class JuegoFreeToPlay extends Videojuego {

    private String modoPrincipal;          // Competitivo, Cooperativo o Aventura
    private int cantidadPasesExpansiones;  // 0 a 20

    public JuegoFreeToPlay() {
        super();
    }

    public JuegoFreeToPlay(String codigo, String titulo, LocalDate fechaLanzamiento,
                           String desarrollador, String plataforma, int tiempoJuego,
                           int valoracion, String estado, String modoPrincipal,
                           int cantidadPasesExpansiones) {
        super(codigo, titulo, fechaLanzamiento, desarrollador, plataforma, tiempoJuego, valoracion, estado);
        this.modoPrincipal = modoPrincipal;
        this.cantidadPasesExpansiones = cantidadPasesExpansiones;
    }

    public String getModoPrincipal() {
        return modoPrincipal;
    }

    public void setModoPrincipal(String modoPrincipal) {
        this.modoPrincipal = modoPrincipal;
    }

    public int getCantidadPasesExpansiones() {
        return cantidadPasesExpansiones;
    }

    public void setCantidadPasesExpansiones(int cantidadPasesExpansiones) {
        this.cantidadPasesExpansiones = cantidadPasesExpansiones;
    }

    @Override
    public double calcularValorEstimado() {
        return cantidadPasesExpansiones * 6.0;
    }

    @Override
    public String obtenerDetalleLicencia() {
        return String.format("%s [%s] | Plataforma: %s | Licencia: Acceso gratuito Free-to-Play (Modo %s, %d pases/expansiones) | Estado: %s",
                titulo, codigo, plataforma, modoPrincipal, cantidadPasesExpansiones, estado);
    }
}