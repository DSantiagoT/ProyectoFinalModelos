package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.ConflictoException;
import edu.modelos.nodocowork.dominio.NoEncontradoException;
import edu.modelos.nodocowork.dominio.PagoRechazadoException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// EL TRADUCTOR DE ERRORES (reemplaza los try/catch de App.java).
// El dominio solo lanza excepciones, sin saber nada de HTTP. Esta clase decide, en UN solo
// lugar, que codigo de estado le corresponde a cada una, y responde siempre {"error": "..."}.
//
// @RestControllerAdvice: "esta clase vigila a TODOS los controladores; si alguno deja escapar
// una excepcion, mira aqui si hay un metodo que sepa responderla".
@RestControllerAdvice
public class ManejadorErrores {

    // 400: el cliente envio datos invalidos (fuera de horario, aforo, tarifa que no existe...)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datoInvalido(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 404: el espacio o la reserva no existen
    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 409: choca con el estado actual (franja ocupada, transicion de estado no permitida)
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, String>> conflicto(ConflictoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    // 402: la pasarela de pago rechazo el cobro
    @ExceptionHandler(PagoRechazadoException.class)
    public ResponseEntity<Map<String, String>> pagoRechazado(PagoRechazadoException e) {
        return responder(HttpStatus.PAYMENT_REQUIRED, e.getMessage());
    }

    // 400: el JSON esta mal escrito, falta el cuerpo, o un dato tiene el tipo equivocado
    // (por ejemplo "horaInicio":"nueve" o una fecha que no es AAAA-MM-DD). Esto lo detecta
    // Spring antes de llegar a nuestro codigo.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST,
                "El cuerpo de la peticion no es un JSON valido o tiene un dato con el tipo equivocado");
    }

    // 400: falta un parametro de la query (?fecha=...&desde=...&hasta=...)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> faltaParametro(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parametro: " + e.getParameterName());
    }

    // 400: un parametro de la ruta o de la query tiene el tipo equivocado (/api/reservas/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> tipoEquivocado(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "Valor invalido para " + e.getName() + ": " + e.getValue());
    }

    private ResponseEntity<Map<String, String>> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }
}
