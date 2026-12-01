package edu.modelos.nodocowork.dominio;

// NoEncontradoException.java
// Se lanza cuando se pide algo que no existe: un espacio o una reserva.
// El dominio no sabe nada de HTTP; la capa web (ManejadorErrores) la traduce a 404.
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
