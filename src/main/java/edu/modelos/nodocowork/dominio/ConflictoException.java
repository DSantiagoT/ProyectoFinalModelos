package edu.modelos.nodocowork.dominio;

// ConflictoException.java
// Se lanza cuando la peticion esta bien escrita pero choca con lo que ya existe:
// el espacio ya esta reservado en esa franja, o la reserva no permite esa transicion
// (por ejemplo, confirmar una reserva cancelada). La capa web la traduce a 409.
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
