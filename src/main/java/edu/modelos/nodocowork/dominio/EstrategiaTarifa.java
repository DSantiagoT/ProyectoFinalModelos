package edu.modelos.nodocowork.dominio;

// EstrategiaTarifa.java
// STRATEGY: la interfaz que representa "una forma de cobrar el uso de un espacio".
// Por hora, por dia, con membresia... cada forma es una clase distinta e intercambiable.
// Quien calcula el precio (CotizacionEspacio) no sabe cual le toco: solo llama a calcular().
public interface EstrategiaTarifa {

    // Nombre para mostrar en el detalle de la reserva, por ejemplo "por hora".
    String nombre();

    // Cuanto cuesta usar ese espacio en esa franja (sin servicios adicionales).
    int calcular(Espacio espacio, Franja franja);

    // true si solo la pueden usar los clientes con membresia. Por defecto, no.
    // (Es un metodo "default": las tarifas que no lo necesiten no tienen que escribirlo.)
    default boolean soloMiembros() {
        return false;
    }
}
