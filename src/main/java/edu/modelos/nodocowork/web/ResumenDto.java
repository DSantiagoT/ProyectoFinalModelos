package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.EventoReserva;
import edu.modelos.nodocowork.dominio.ResumenReservas;

// LO QUE SALE en GET /api/resumen, por ejemplo:
//   {"creadas":3,"confirmadas":2,"canceladas":1,"pagadas":1,"ingresos":205000}
public record ResumenDto(int creadas, int confirmadas, int canceladas, int pagadas, int ingresos) {

    public static ResumenDto desde(ResumenReservas resumen) {
        return new ResumenDto(
                resumen.cantidad(EventoReserva.CREADA),
                resumen.cantidad(EventoReserva.CONFIRMADA),
                resumen.cantidad(EventoReserva.CANCELADA),
                resumen.cantidad(EventoReserva.PAGADA),
                resumen.getIngresos());
    }
}
