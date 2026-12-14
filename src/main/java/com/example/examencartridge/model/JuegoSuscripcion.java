package com.example.examencartridge.model;

import java.time.LocalDate;

public class JuegoSuscripcion extends Videojuego {

    private String servicio;  // Game Pass, EA Play o Ubisoft+
    private int mesesActivos; // 1 a 36

    public JuegoSuscripcion() {
        super();
    }

    public JuegoSuscripcion(String codigo, String titulo, LocalDate fechaLanzamiento,
                            String desarrollador, String plataforma, int tiempoJuego,
                            int valoracion, String estado, String servicio, int mesesActivos) {
        super(codigo, titulo, fechaLanzamiento, desarrollador, plataforma, tiempoJuego, valoracion, estado);
        this.servicio = servicio;
        this.mesesActivos = mesesActivos;
    }

    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {
        this.servicio = servicio;
    }

    public int getMesesActivos() {
        return mesesActivos;
    }

    public void setMesesActivos(int mesesActivos) {
        this.mesesActivos = mesesActivos;
    }

    @Override
    public double calcularValorEstimado() {
        return 8.5 * mesesActivos;
    }

    @Override
    public String obtenerDetalleLicencia() {
        return String.format("%s [%s] | Plataforma: %s | Licencia: Suscripción temporal vía %s (%d meses activos) | Estado: %s",
                titulo, codigo, plataforma, servicio, mesesActivos, estado);
    }
}
