package edu.modelos.nodocowork.dominio;

// Confirmada.java
// ESTADO CONCRETO: la reserva esta confirmada. Se puede cancelar o pagar.
// Es el UNICO estado que llama a la pasarela de pago: en cualquier otro estado el cobro
// ni siquiera se intenta.
public class Confirmada extends EstadoReserva {

    @Override
    public String nombre() {
        return "CONFIRMADA";
    }

    @Override
    public void cancelar(Reserva reserva) {
        reserva.setEstado(new Cancelada());
    }

    @Override
    public Pago pagar(Reserva reserva, ProcesadorPago procesador, String tarjeta) {
        // Si la pasarela rechaza el cobro, cobrar() lanza PagoRechazadoException y la
        // linea siguiente no se ejecuta: la reserva se queda CONFIRMADA.
        Pago pago = procesador.cobrar(reserva.getId(), reserva.getPrecio(), tarjeta);
        reserva.setEstado(new Finalizada());
        return pago;
    }
}
