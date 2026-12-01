package edu.modelos.nodocowork.dominio;

// AvisoAdministrador.java
// OBSERVADOR CONCRETO: el administrador del coworking ve en consola todo lo que pasa.
public class AvisoAdministrador implements ObservadorReserva {

    @Override
    public void alCambiar(EventoReserva evento, Reserva reserva) {
        System.out.println("[Admin] Reserva #" + reserva.getId() + " " + evento
                + " | " + reserva.getEspacio().getNombre()
                + " | " + reserva.getFranja()
                + " | $" + reserva.getPrecio());
    }
}
