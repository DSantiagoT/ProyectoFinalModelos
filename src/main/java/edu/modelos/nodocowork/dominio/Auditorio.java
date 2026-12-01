package edu.modelos.nodocowork.dominio;

// Auditorio.java
// PRODUCTO CONCRETO: el espacio grande para eventos. Tiene una regla propia:
// se reserva minimo por 2 horas (montar y desmontar un evento toma tiempo).
public class Auditorio extends Espacio {

    public Auditorio(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public String getTipo() {
        return "Auditorio";
    }

    @Override
    public int getCapacidad() {
        return 80;
    }

    @Override
    public int getTarifaHora() {
        return 200000;
    }

    @Override
    public int getHorasMinimas() {
        return 2;
    }
}
