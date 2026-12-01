package edu.modelos.nodocowork.dominio;

// ValidadorDisponibilidad.java
// VALIDADOR CONCRETO: la reserva no se puede cruzar con otra del mismo espacio.
// Va de ULTIMO en la cadena porque es el que mas trabajo hace (recorre las reservas):
// si una regla sencilla ya fallo, no vale la pena consultarlo.
public class ValidadorDisponibilidad extends ValidadorReserva {

    // El registro llega desde afuera: es el mismo que usa la fachada (agregacion).
    private final RegistroReservas registro;

    public ValidadorDisponibilidad(RegistroReservas registro) {
        this.registro = registro;
    }

    @Override
    public void validar(Reserva reserva) {
        if (registro.hayCruce(reserva.getEspacio(), reserva.getFranja())) {
            throw new ConflictoException("El espacio " + reserva.getEspacio().getCodigo()
                    + " ya esta reservado el " + reserva.getFranja());
        }
        pasarAlSiguiente(reserva);
    }
}
