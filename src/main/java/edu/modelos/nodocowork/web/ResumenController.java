package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.ResumenReservas;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// F6: el resumen que va armando el observador ResumenReservas con los avisos de la fachada.
@RestController
public class ResumenController {

    private final ResumenReservas resumen;

    // Spring entrega el MISMO ResumenReservas que se suscribio a la fachada en CoworkConfig.
    public ResumenController(ResumenReservas resumen) {
        this.resumen = resumen;
    }

    // GET /api/resumen
    @GetMapping("/api/resumen")
    public ResumenDto resumen() {
        return ResumenDto.desde(resumen);
    }
}
