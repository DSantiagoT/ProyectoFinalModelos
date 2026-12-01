package edu.modelos.nodocowork.dominio;

// Cotizacion.java
// COMPONENTE del Decorator: "algo que tiene una descripcion y un precio".
// Lo es el cobro base del espacio y lo es tambien ese cobro envuelto con servicios adicionales.
// Por eso el resto del programa no nota la diferencia entre una reserva con o sin servicios.
public interface Cotizacion {

    // Texto del detalle, por ejemplo "Sala Andes 3 h (por hora) + proyector".
    String descripcion();

    // Precio en pesos colombianos.
    int precio();
}
