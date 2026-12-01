package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Franja;
import edu.modelos.nodocowork.dominio.SolicitudReserva;
import java.time.LocalDate;
import java.util.List;

// LO QUE LLEGA: el cuerpo JSON de POST /api/reservas. Por ejemplo:
//   {"espacio":"S-01","fecha":"2026-12-01","horaInicio":9,"horaFin":12,
//    "cliente":"Ana Torres","miembro":false,"asistentes":6,"tarifa":"hora",
//    "servicios":["proyector","cafe"],"notas":"Reunion de equipo"}
// Spring convierte ese texto en un objeto de esta clase (DESERIALIZACION).
// Los nombres de los campos deben coincidir con las claves del JSON.
//
// Los numeros y el booleano son Integer/Boolean (y no int/boolean) para que, si el cliente
// no los envia, lleguen como null y el Builder del dominio ponga su valor por defecto.
public record NuevaReservaDto(String espacio, LocalDate fecha, Integer horaInicio, Integer horaFin,
                              String cliente, Boolean miembro, Integer asistentes, String tarifa,
                              List<String> servicios, String notas) {

    // Convierte lo que llego por la red en la solicitud que entiende el dominio.
    public SolicitudReserva aSolicitud() {
        Franja franja = Franja.de(fecha, horaInicio, horaFin);
        return new SolicitudReserva(espacio, franja, cliente, miembro, asistentes, tarifa, servicios, notas);
    }
}
