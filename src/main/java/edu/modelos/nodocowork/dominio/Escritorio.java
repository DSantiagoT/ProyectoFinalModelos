package edu.modelos.nodocowork.dominio;

// Escritorio.java
// PRODUCTO CONCRETO: un puesto individual en la zona compartida.
public class Escritorio extends Espacio {

    public Escritorio(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() {
        return "Escritorio";
    }

    @Override
    public int getCapacidad() {
        return 1;
    }

    @Override
    public int getTarifaHora() {
        return 12000;
    }

    @Override
    public int getHorasMinimas() {
        return 1;
    }
}
