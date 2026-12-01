package edu.modelos.nodocowork.dominio;

import java.util.List;

// SolicitudReserva.java
// Lo que el cliente PIDE, tal como llega: codigos y textos, y varios pueden faltar (null).
// No es todavia una reserva: la fachada busca el espacio, la tarifa y los servicios que
// nombra, y con eso arma la Reserva de verdad usando el Builder.
public record SolicitudReserva(String espacio, Franja franja, String cliente, Boolean miembro,
                               Integer asistentes, String tarifa, List<String> servicios, String notas) {

    // Constructor compacto: si no mandan servicios, lista vacia; si no mandan tarifa, "hora".
    // Asi la fachada nunca tiene que preocuparse por esos null.
    public SolicitudReserva {
        if (servicios == null) {
            servicios = List.of();
        }
        if (tarifa == null || tarifa.isBlank()) {
            tarifa = "hora";
        }
    }
}
