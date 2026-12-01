package edu.modelos.nodocowork.dominio;

// Pendiente.java
// ESTADO CONCRETO: la reserva se acaba de crear. Se puede confirmar o cancelar,
// pero todavia no se puede pagar.
public class Pendiente extends EstadoReserva {

    @Override
    public String nombre() {
        return "PENDIENTE";
    }

    @Override
    public void confirmar(Reserva reserva) {
        reserva.setEstado(new Confirmada());
    }

    @Override
    public void cancelar(Reserva reserva) {
        reserva.setEstado(new Cancelada());
    }

    @Override
    public Pago pagar(Reserva reserva, ProcesadorPago procesador, String tarjeta) {
        // Mensaje mas claro que el de la clase base: le dice al cliente que hacer.
        throw new ConflictoException("Primero debe confirmar la reserva para poder pagarla");
    }
}
