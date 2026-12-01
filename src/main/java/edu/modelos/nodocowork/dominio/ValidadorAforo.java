package edu.modelos.nodocowork.dominio;

// ValidadorAforo.java
// VALIDADOR CONCRETO: la reserva no puede superar la capacidad del espacio.
// La capacidad la sabe cada tipo de espacio (la regla vive en el producto del Factory Method).
public class ValidadorAforo extends ValidadorReserva {

    @Override
    public void validar(Reserva reserva) {
        Espacio espacio = reserva.getEspacio();
        if (reserva.getAsistentes() > espacio.getCapacidad()) {
            throw new IllegalArgumentException(espacio.getNombre() + " tiene capacidad para "
                    + espacio.getCapacidad() + " persona(s) y la reserva es para " + reserva.getAsistentes());
        }
        pasarAlSiguiente(reserva);
    }
}
