package edu.modelos.nodocowork.dominio;

// ValidadorMembresia.java
// VALIDADOR CONCRETO: las tarifas exclusivas de miembros solo las usan los miembros.
// Fijate que no pregunta "si la tarifa se llama membresia": le pregunta a la estrategia.
public class ValidadorMembresia extends ValidadorReserva {

    @Override
    public void validar(Reserva reserva) {
        if (reserva.getTarifa().soloMiembros() && !reserva.esMiembro()) {
            throw new IllegalArgumentException("La tarifa " + reserva.getTarifa().nombre()
                    + " es solo para clientes con membresia");
        }
        pasarAlSiguiente(reserva);
    }
}
