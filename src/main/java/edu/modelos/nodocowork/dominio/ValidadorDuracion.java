package edu.modelos.nodocowork.dominio;

// ValidadorDuracion.java
// VALIDADOR CONCRETO: cada tipo de espacio tiene un minimo de horas (el auditorio, 2).
public class ValidadorDuracion extends ValidadorReserva {

    @Override
    public void validar(Reserva reserva) {
        Espacio espacio = reserva.getEspacio();
        if (reserva.getFranja().horas() < espacio.getHorasMinimas()) {
            throw new IllegalArgumentException("Un espacio tipo " + espacio.getTipo()
                    + " se reserva minimo por " + espacio.getHorasMinimas() + " horas");
        }
        pasarAlSiguiente(reserva);
    }
}
