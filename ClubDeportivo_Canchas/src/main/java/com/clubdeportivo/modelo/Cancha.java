package com.clubdeportivo.modelo;

// Clase que representa una cancha de la tabla canchas
public class Cancha {

    private int idCancha;
    private String tipo;
    private String nombre;
    private double precio;
    private String estado; // "Disponible" o "En mantenimiento"

    public Cancha(int idCancha, String tipo, String nombre, double precio, String estado) {
        this.idCancha = idCancha;
        this.tipo = tipo;
        this.nombre = nombre;
        this.precio = precio;
        this.estado = estado;
    }

    public int getIdCancha() {
        return idCancha;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isEnMantenimiento() {
        return estado.equals("En mantenimiento");
    }
}
