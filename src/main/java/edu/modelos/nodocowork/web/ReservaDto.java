package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Reserva;
import java.time.LocalDate;
import java.util.List;

// LO QUE SALE: el JSON de una reserva. Lo devuelven crear, consultar, confirmar, cancelar y pagar.
// Separado de Reserva a proposito: Reserva es una decision interna; esto es el contrato publico.
public record ReservaDto(int id, String espacio, String nombreEspacio, LocalDate fecha,
                         int horaInicio, int horaFin, String cliente, String tipoCliente,
                         int asistentes, String tarifa, List<String> servicios, String detalle,
                         int precio, String estado, String referenciaPago, String notas) {

    // Convierte el objeto del dominio en el objeto que viaja por la red.
    public static ReservaDto desde(Reserva r) {
        return new ReservaDto(
                r.getId(),
                r.getEspacio().getCodigo(),
                r.getEspacio().getNombre(),
                r.getFranja().fecha(),
                r.getFranja().horaInicio(),
                r.getFranja().horaFin(),
                r.getCliente(),
                r.esMiembro() ? "miembro" : "ocasional",
                r.getAsistentes(),
                r.getTarifa().nombre(),
                r.getServicios(),
                r.getDetalle(),
                r.getPrecio(),
                r.getEstado(),
                r.getReferenciaPago(),
                r.getNotas());
    }
}
