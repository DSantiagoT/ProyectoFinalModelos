package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Espacio;

// LO QUE SALE en GET /api/espacios, por ejemplo:
//   {"codigo":"S-01","nombre":"Sala Andes","tipo":"Sala de reuniones","capacidad":10,...}
// DTO = "Data Transfer Object": una clase hecha SOLO para viajar por la red. Es el contrato
// publico con los clientes de la API; si manana cambia Espacio, el JSON puede seguir igual.
public record EspacioDto(String codigo, String nombre, String tipo, int capacidad,
                         int tarifaHora, int horasMinimas) {

    public static EspacioDto desde(Espacio espacio) {
        return new EspacioDto(espacio.getCodigo(), espacio.getNombre(), espacio.getTipo(),
                espacio.getCapacidad(), espacio.getTarifaHora(), espacio.getHorasMinimas());
    }
}
