package edu.modelos.nodocowork.dominio;

import java.time.LocalDate;

// Franja.java
// Una fecha y un rango de horas ENTERAS: desde horaInicio hasta horaFin.
// Ejemplo: 2026-12-01 de 9 a 12 son 3 horas. Usamos horas enteras para no complicar el ejemplo.
public record Franja(LocalDate fecha, int horaInicio, int horaFin) {

    // Constructor compacto: se ejecuta siempre al crear el record y revisa que la franja
    // tenga sentido por si misma. (Si cae dentro del horario de atencion lo revisa la cadena
    // de validaciones, porque esa es una regla del negocio y no de la franja.)
    public Franja {
        if (fecha == null) {
            throw new IllegalArgumentException("Debe indicar la fecha");
        }
        if (horaInicio < 0 || horaFin > 24 || horaInicio >= horaFin) {
            throw new IllegalArgumentException("Franja invalida: la hora de inicio debe ser menor que la de fin (0 a 24)");
        }
    }

    // Crea una franja con datos que pueden venir incompletos (por ejemplo, desde un JSON
    // donde el cliente olvido una hora). Asi el error es claro y no un NullPointerException.
    public static Franja de(LocalDate fecha, Integer horaInicio, Integer horaFin) {
        if (fecha == null || horaInicio == null || horaFin == null) {
            throw new IllegalArgumentException("Debe indicar la fecha, la hora de inicio y la hora de fin");
        }
        return new Franja(fecha, horaInicio, horaFin);
    }

    public int horas() {
        return horaFin - horaInicio;
    }

    // Dos franjas se cruzan si son el mismo dia y los rangos de horas se solapan.
    // Ojo: 9-12 y 12-14 NO se cruzan (una termina justo cuando empieza la otra).
    public boolean seCruzaCon(Franja otra) {
        return fecha.equals(otra.fecha) && horaInicio < otra.horaFin && otra.horaInicio < horaFin;
    }

    @Override
    public String toString() {
        return fecha + " de " + horaInicio + ":00 a " + horaFin + ":00";
    }
}
