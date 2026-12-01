package edu.modelos.nodocowork.dominio;

// SalaReuniones.java
// PRODUCTO CONCRETO: una sala cerrada para equipos pequenos.
public class SalaReuniones extends Espacio {

    public SalaReuniones(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() {
        return "Sala de reuniones";
    }

    @Override
    public int getCapacidad() {
        return 10;
    }

    @Override
    public int getTarifaHora() {
        return 50000;
    }

    @Override
    public int getHorasMinimas() {
        return 1;
    }
}
