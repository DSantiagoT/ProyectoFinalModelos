package edu.modelos.nodocowork.dominio;

// ObservadorReserva.java
// OBSERVER: la interfaz de quien quiere enterarse cuando a una reserva le pasa algo
// (se crea, se confirma, se cancela o se paga). La fachada llamara a este metodo en todos
// los observadores suscritos, sin saber quienes son ni que hacen con el aviso.
public interface ObservadorReserva {

    void alCambiar(EventoReserva evento, Reserva reserva);
}
