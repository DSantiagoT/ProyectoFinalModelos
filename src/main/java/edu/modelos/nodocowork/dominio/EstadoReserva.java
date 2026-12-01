package edu.modelos.nodocowork.dominio;

// EstadoReserva.java
// STATE: el comportamiento de una reserva cambia segun el estado en que este.
//
// Esta clase base dice "por defecto, nada esta permitido": cada estado concreto
// sobrescribe SOLO las transiciones que si permite. Asi no se repite el mismo
// "no se puede..." en los cuatro estados (la guia de comportamiento lo menciona:
// una clase abstracta intermedia evita duplicar codigo entre estados).
public abstract class EstadoReserva {

    // Nombre que se muestra, por ejemplo "PENDIENTE".
    public abstract String nombre();

    // Las reservas en este estado bloquean el espacio para otras reservas? Por defecto, si.
    public boolean ocupaEspacio() {
        return true;
    }

    public void confirmar(Reserva reserva) {
        throw noPermitido("confirmar");
    }

    public void cancelar(Reserva reserva) {
        throw noPermitido("cancelar");
    }

    public Pago pagar(Reserva reserva, ProcesadorPago procesador, String tarjeta) {
        throw noPermitido("pagar");
    }

    protected ConflictoException noPermitido(String accion) {
        return new ConflictoException("No se puede " + accion + " una reserva en estado " + nombre());
    }
}
