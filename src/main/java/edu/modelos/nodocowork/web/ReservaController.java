package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.CoworkFachada;
import edu.modelos.nodocowork.dominio.Reserva;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// F2 a F5: crear, consultar, confirmar, cancelar y pagar reservas.
// Cada metodo es UNA linea que llama a la fachada: si el dominio rechaza algo, lanza una
// excepcion y ManejadorErrores la convierte en el codigo HTTP que corresponde.
@RestController
public class ReservaController {

    private final CoworkFachada fachada;

    public ReservaController(CoworkFachada fachada) {
        this.fachada = fachada;
    }

    // F2. POST /api/reservas  (cuerpo JSON: ver NuevaReservaDto)
    // @RequestBody: "convierte el cuerpo JSON en un NuevaReservaDto".
    // ResponseEntity: para responder 201 (Created) en lugar del 200 por defecto.
    @PostMapping("/api/reservas")
    public ResponseEntity<ReservaDto> crear(@RequestBody NuevaReservaDto solicitud) {
        Reserva reserva = fachada.crearReserva(solicitud.aSolicitud());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaDto.desde(reserva));
    }

    // GET /api/reservas  (no lo pide el enunciado, pero ayuda a ver todo durante las pruebas)
    @GetMapping("/api/reservas")
    public List<ReservaDto> listar() {
        return fachada.listarReservas().stream().map(ReservaDto::desde).toList();
    }

    // F3. GET /api/reservas/1
    @GetMapping("/api/reservas/{id}")
    public ReservaDto consultar(@PathVariable int id) {
        return ReservaDto.desde(fachada.buscarReserva(id));
    }

    // F4. POST /api/reservas/1/confirmar
    @PostMapping("/api/reservas/{id}/confirmar")
    public ReservaDto confirmar(@PathVariable int id) {
        return ReservaDto.desde(fachada.confirmar(id));
    }

    // F4. POST /api/reservas/1/cancelar
    @PostMapping("/api/reservas/{id}/cancelar")
    public ReservaDto cancelar(@PathVariable int id) {
        return ReservaDto.desde(fachada.cancelar(id));
    }

    // F5. POST /api/reservas/1/pago  (cuerpo JSON: {"tarjeta":"4111111111111111"})
    @PostMapping("/api/reservas/{id}/pago")
    public ReservaDto pagar(@PathVariable int id, @RequestBody PagoSolicitud pago) {
        return ReservaDto.desde(fachada.pagar(id, pago.tarjeta()));
    }
}
