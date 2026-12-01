package edu.modelos.nodocowork.web;

import java.time.LocalDate;

// LO QUE SALE en GET /api/espacios/{codigo}/disponibilidad, por ejemplo:
//   {"espacio":"S-01","fecha":"2026-12-01","desde":9,"hasta":12,"disponible":false}
public record DisponibilidadDto(String espacio, LocalDate fecha, int desde, int hasta, boolean disponible) { }
