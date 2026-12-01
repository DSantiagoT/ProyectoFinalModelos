package edu.modelos.nodocowork.externo;

// PasarelaPagosExterna.java
// SIMULA la libreria de un proveedor de pagos externo. En la vida real seria un .jar o una
// API de un tercero: NO la escribimos nosotros y NO la podemos modificar. Por eso esta en su
// propio paquete, fuera del dominio.
//
// Fijate que su "idioma" no coincide con el nuestro:
//   - recibe el valor en CENTAVOS (long) y la moneda aparte, no pesos enteros;
//   - la referencia es un texto del comercio, no el numero de la reserva;
//   - no lanza excepciones: responde con un codigo ("00" = aprobada, "51" = fondos insuficientes...).
// Esa diferencia es justo lo que resuelve AdaptadorPasarela.
public class PasarelaPagosExterna {

    private int consecutivo = 5000;

    public RespuestaTransaccion procesarTransaccion(String referenciaComercio, long valorCentavos,
                                                    String moneda, String numeroTarjeta) {
        System.out.println("[Pasarela externa] " + referenciaComercio + ": cobro de "
                + valorCentavos + " centavos " + moneda);

        // Reglas de la simulacion:
        //   - la tarjeta debe tener 16 digitos;
        //   - una tarjeta que termina en 0000 no tiene fondos;
        //   - cualquier otra se aprueba.
        if (numeroTarjeta == null || !numeroTarjeta.matches("\\d{16}")) {
            return new RespuestaTransaccion("14", null, "Numero de tarjeta invalido");
        }
        if (numeroTarjeta.endsWith("0000")) {
            return new RespuestaTransaccion("51", null, "Fondos insuficientes");
        }
        consecutivo++;
        return new RespuestaTransaccion("00", "TX-" + consecutivo, "Aprobada");
    }
}
