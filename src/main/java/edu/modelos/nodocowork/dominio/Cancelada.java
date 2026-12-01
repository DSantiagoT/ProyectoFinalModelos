package edu.modelos.nodocowork.dominio;

// Cancelada.java
// ESTADO CONCRETO final: no permite ninguna accion (hereda los "no se puede" de la base)
// y libera el espacio para que otro cliente lo pueda reservar.
public class Cancelada extends EstadoReserva {

    @Override
    public String nombre() {
        return "CANCELADA";
    }

    @Override
    public boolean ocupaEspacio() {
        return false;
    }
}
