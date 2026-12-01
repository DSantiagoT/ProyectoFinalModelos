package edu.modelos.nodocowork.dominio;

// ValidadorReserva.java
// CHAIN OF RESPONSIBILITY: manejador base de la cadena de validaciones.
// Guarda la referencia al siguiente eslabon y ofrece el codigo comun para pasarle la reserva.
//
// Cada validador concreto revisa UNA regla. Si la regla no se cumple, lanza una excepcion
// y la cadena se corta ahi; si se cumple, le pasa la reserva al siguiente.
// Agregar, quitar o reordenar reglas es cuestion de armar la cadena de otra forma
// (eso se hace en la configuracion), sin tocar los validadores.
public abstract class ValidadorReserva {

    private ValidadorReserva siguiente;

    // Devuelve el validador recibido para poder encadenar: a.encadenar(b).encadenar(c)
    public ValidadorReserva encadenar(ValidadorReserva siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    // Revisa la reserva. Si algo esta mal, LANZA una excepcion con el motivo.
    public abstract void validar(Reserva reserva);

    // Comportamiento por defecto: si hay otro eslabon, le pasa la reserva.
    protected void pasarAlSiguiente(Reserva reserva) {
        if (siguiente != null) {
            siguiente.validar(reserva);
        }
    }
}
