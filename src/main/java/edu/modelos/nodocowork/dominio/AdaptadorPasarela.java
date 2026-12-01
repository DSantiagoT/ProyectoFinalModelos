package edu.modelos.nodocowork.dominio;

import edu.modelos.nodocowork.externo.PasarelaPagosExterna;
import edu.modelos.nodocowork.externo.RespuestaTransaccion;

// AdaptadorPasarela.java
// ADAPTER: hace que la pasarela externa "parezca" un ProcesadorPago de nuestro dominio.
// Traduce en los dos sentidos:
//   ida:    numero de reserva -> referencia "NODO-00007", pesos -> centavos, moneda "COP"
//   vuelta: codigo "00" -> un Pago; cualquier otro codigo -> PagoRechazadoException
// Ninguna otra clase del dominio conoce a PasarelaPagosExterna.
public class AdaptadorPasarela implements ProcesadorPago {

    private static final String MONEDA = "COP";

    // La pasarela llega desde afuera por el constructor (agregacion).
    private final PasarelaPagosExterna pasarela;

    public AdaptadorPasarela(PasarelaPagosExterna pasarela) {
        this.pasarela = pasarela;
    }

    @Override
    public Pago cobrar(int idReserva, int montoPesos, String tarjeta) {
        // 1) Traducir NUESTROS datos al formato de la pasarela
        String referencia = String.format("NODO-%05d", idReserva);
        long centavos = montoPesos * 100L;
        String numero = tarjeta.replace(" ", "").replace("-", "");

        // 2) Llamar a la pasarela
        RespuestaTransaccion respuesta = pasarela.procesarTransaccion(referencia, centavos, MONEDA, numero);

        // 3) Traducir SU respuesta a nuestro dominio
        if (!respuesta.codigo().equals("00")) {
            throw new PagoRechazadoException("Pago rechazado por la pasarela: " + respuesta.mensaje());
        }
        return new Pago(respuesta.idTransaccion(), montoPesos);
    }
}
