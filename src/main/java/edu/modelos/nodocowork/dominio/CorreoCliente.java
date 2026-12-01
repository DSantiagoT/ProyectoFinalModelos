package edu.modelos.nodocowork.dominio;

// CorreoCliente.java
// OBSERVADOR CONCRETO: simula el correo que le llega al cliente (no envia nada de verdad,
// solo lo imprime). Si manana se envia un correo real, cambia esta clase y nada mas.
public class CorreoCliente implements ObservadorReserva {

    @Override
    public void alCambiar(EventoReserva evento, Reserva reserva) {
        System.out.println("[Correo] Para " + reserva.getCliente() + ": su reserva #" + reserva.getId()
                + " en " + reserva.getEspacio().getNombre() + " fue " + evento.name().toLowerCase());
    }
}
