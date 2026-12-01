package edu.modelos.nodocowork.dominio;

// Finalizada.java
// ESTADO CONCRETO final: la reserva ya se pago y quedo cerrada. No se puede confirmar,
// cancelar ni pagar otra vez (hereda los "no se puede" de la base).
public class Finalizada extends EstadoReserva {

    @Override
    public String nombre() {
        return "FINALIZADA";
    }
}
