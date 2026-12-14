package com.example.examencartridge.model;

import java.util.ArrayList;
import java.util.List;

public class Coleccion {

    public static final int MAX_VIDEOJUEGOS = 10; // Regla R2

    private int id;
    private String nombre;
    private String descripcion;
    private List<Videojuego> videojuegos;

    public Coleccion() {
        this.videojuegos = new ArrayList<>();
    }

    public Coleccion(int id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.videojuegos = new ArrayList<>();
    }

    public boolean agregarVideojuego(Videojuego juego) {
        if (juego == null || videojuegos.size() >= MAX_VIDEOJUEGOS) {
            return false;
        }
        boolean yaExiste = videojuegos.stream()
                .anyMatch(v -> v.getCodigo().equalsIgnoreCase(juego.getCodigo()));
        if (yaExiste) {
            return false;
        }
        return videojuegos.add(juego);
    }

    public boolean eliminarVideojuego(String codigoJuego) {
        return videojuegos.removeIf(v -> v.getCodigo().equalsIgnoreCase(codigoJuego));
    }

    public double calcularValorTotalColeccion() {
        return videojuegos.stream()
                .mapToDouble(Videojuego::calcularValorEstimado)
                .sum();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Videojuego> getVideojuegos() {
        return videojuegos;
    }

    public void setVideojuegos(List<Videojuego> videojuegos) {
        this.videojuegos = (videojuegos != null) ? videojuegos : new ArrayList<>();
    }

    @Override
    public String toString() {
        return nombre + " (" + videojuegos.size() + "/" + MAX_VIDEOJUEGOS + ")";
    }
}