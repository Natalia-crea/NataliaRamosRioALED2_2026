package com.clubdeportivo.modelo;

// Clase que representa una reserva de la tabla reservas
public class Reserva {

    private int idReserva;
    private int idCancha;
    private String nombreCancha; // tipo + nombre, viene de la tabla canchas (join)
    private String cliente;
    private String fecha; // dd/mm/aaaa
    private String hora;  // HH:mm
    private double precio; // precio por hora de la cancha (join)

    public Reserva(int idReserva, int idCancha, String nombreCancha, String cliente,
                    String fecha, String hora, double precio) {
        this.idReserva = idReserva;
        this.idCancha = idCancha;
        this.nombreCancha = nombreCancha;
        this.cliente = cliente;
        this.fecha = fecha;
        this.hora = hora;
        this.precio = precio;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public int getIdCancha() {
        return idCancha;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public String getCliente() {
        return cliente;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public double getPrecio() {
        return precio;
    }
}
