package edu.modelos.nodocowork.web;

// LO QUE LLEGA en POST /api/reservas/{id}/pago, por ejemplo: {"tarjeta":"4111111111111111"}
// (Tarjeta simulada: en la pasarela de prueba, las que terminan en 0000 no tienen fondos.)
public record PagoSolicitud(String tarjeta) { }
