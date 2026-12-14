package com.example.examencartridge.model;

import java.time.LocalDate;

public abstract class Videojuego implements Catalogable {

    protected String codigo;
    protected String titulo;
    protected LocalDate fechaLanzamiento;
    protected String desarrollador;
    protected String plataforma; // Steam, Epic Games, GOG, Xbox PC, Battle.net
    protected int tiempoJuego;   // 0 a 10.000 minutos
    protected int valoracion;    // 0 a 5 estrellas
    protected String estado;     // Pendiente, Jugando, Completado, Abandonado

    public Videojuego() {
    }

    public Videojuego(String codigo, String titulo, LocalDate fechaLanzamiento,
                      String desarrollador, String plataforma, int tiempoJuego,
                      int valoracion, String estado) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.fechaLanzamiento = fechaLanzamiento;
        this.desarrollador = desarrollador;
        this.plataforma = plataforma;
        this.tiempoJuego = tiempoJuego;
        this.valoracion = valoracion;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFechaLanzamiento() {
        return fechaLanzamiento;
    }

    public void setFechaLanzamiento(LocalDate fechaLanzamiento) {
        this.fechaLanzamiento = fechaLanzamiento;
    }

    public String getDesarrollador() {
        return desarrollador;
    }

    public void setDesarrollador(String desarrollador) {
        this.desarrollador = desarrollador;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public int getTiempoJuego() {
        return tiempoJuego;
    }

    public void setTiempoJuego(int tiempoJuego) {
        this.tiempoJuego = tiempoJuego;
    }

    public int getValoracion() {
        return valoracion;
    }

    public void setValoracion(int valoracion) {
        this.valoracion = valoracion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo + " (" + plataforma + ")";
    }
}
