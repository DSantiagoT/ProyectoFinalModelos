package edu.modelos.nodocowork.dominio;

// PagoRechazadoException.java
// Se lanza cuando la pasarela de pago externa no aprueba el cobro (tarjeta invalida,
// fondos insuficientes...). La reserva NO cambia de estado. La capa web la traduce a 402.
public class PagoRechazadoException extends RuntimeException {

    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}
