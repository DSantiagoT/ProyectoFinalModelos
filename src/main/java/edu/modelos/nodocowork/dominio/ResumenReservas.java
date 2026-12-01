package edu.modelos.nodocowork.dominio;

import java.util.EnumMap;
import java.util.Map;

// ResumenReservas.java
// OBSERVADOR CONCRETO: va contando cuantas reservas se crearon, confirmaron, cancelaron
// y pagaron, y cuanto dinero entro. Es lo que muestra GET /api/resumen.
// La fachada no sabe que este objeto existe: solo conoce la interfaz ObservadorReserva.
public class ResumenReservas implements ObservadorReserva {

    // evento -> cuantas veces ha ocurrido
    private final Map<EventoReserva, Integer> conteo = new EnumMap<>(EventoReserva.class);
    private int ingresos = 0;

    public ResumenReservas() {
        for (EventoReserva evento : EventoReserva.values()) {
            conteo.put(evento, 0);
        }
    }

    @Override
    public void alCambiar(EventoReserva evento, Reserva reserva) {
        conteo.put(evento, conteo.get(evento) + 1);
        if (evento == EventoReserva.PAGADA) {
            ingresos += reserva.getPrecio();
        }
    }

    public int cantidad(EventoReserva evento) {
        return conteo.get(evento);
    }

    public int getIngresos() {
        return ingresos;
    }
}
