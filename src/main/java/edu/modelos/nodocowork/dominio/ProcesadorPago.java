package edu.modelos.nodocowork.dominio;

// ProcesadorPago.java
// TARGET del Adapter: lo que NUESTRO dominio espera de cualquier forma de cobrar.
// Habla en pesos, con el numero de la reserva, y si algo falla lanza una excepcion.
// Si manana cambiamos de pasarela, solo se escribe otro adaptador: el dominio no cambia.
public interface ProcesadorPago {

    // Cobra el valor de la reserva. Si la pasarela no aprueba, lanza PagoRechazadoException.
    Pago cobrar(int idReserva, int montoPesos, String tarjeta);
}
