package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.CoworkFachada;
import edu.modelos.nodocowork.dominio.Franja;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// F1: listar espacios y consultar disponibilidad.
// Como todos los controladores, solo TRADUCE: HTTP -> llamada a la fachada -> JSON.
// No tiene ninguna regla de negocio.
@RestController
public class EspacioController {

    private final CoworkFachada fachada;

    // Spring entrega la fachada que se creo en CoworkConfig (inyeccion de dependencias).
    public EspacioController(CoworkFachada fachada) {
        this.fachada = fachada;
    }

    // GET /api/espacios
    @GetMapping("/api/espacios")
    public List<EspacioDto> listar() {
        // Convierte cada Espacio del dominio en su DTO.
        return fachada.listarEspacios().stream().map(EspacioDto::desde).toList();
    }

    // GET /api/espacios/S-01/disponibilidad?fecha=2026-12-01&desde=9&hasta=12
    // @RequestParam lee los parametros de la query (lo que va despues de "?").
    // @DateTimeFormat le dice a Spring que la fecha viene como 2026-12-01.
    @GetMapping("/api/espacios/{codigo}/disponibilidad")
    public DisponibilidadDto disponibilidad(@PathVariable String codigo,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                            @RequestParam int desde,
                                            @RequestParam int hasta) {
        boolean disponible = fachada.estaDisponible(codigo, new Franja(fecha, desde, hasta));
        return new DisponibilidadDto(codigo.toUpperCase(), fecha, desde, hasta, disponible);
    }
}
