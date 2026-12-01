package edu.modelos.nodocowork.dominio;

import java.time.DayOfWeek;

// ValidadorHorario.java
// VALIDADOR CONCRETO: solo se reserva dentro del horario de atencion.
// NodoCowork abre de lunes a sabado; las horas de apertura y cierre llegan por el
// constructor (en la version web se leen de application.properties).
public class ValidadorHorario extends ValidadorReserva {

    private final int apertura;
    private final int cierre;

    public ValidadorHorario(int apertura, int cierre) {
        if (apertura < 0 || cierre > 24 || apertura >= cierre) {
            throw new IllegalArgumentException("Horario de atencion invalido: " + apertura + " a " + cierre);
        }
        this.apertura = apertura;
        this.cierre = cierre;
    }

    @Override
    public void validar(Reserva reserva) {
        Franja franja = reserva.getFranja();
        if (franja.fecha().getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("NodoCowork no abre los domingos");
        }
        if (franja.horaInicio() < apertura || franja.horaFin() > cierre) {
            throw new IllegalArgumentException("Fuera del horario de atencion (de "
                    + apertura + ":00 a " + cierre + ":00)");
        }
        pasarAlSiguiente(reserva);
    }
}
