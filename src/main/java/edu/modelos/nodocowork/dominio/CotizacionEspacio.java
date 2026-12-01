package edu.modelos.nodocowork.dominio;

// CotizacionEspacio.java
// COMPONENTE CONCRETO del Decorator: el cobro base, solo por usar el espacio en la franja.
// Aqui COLABORAN dos patrones: el precio base no se calcula aqui, lo calcula la
// ESTRATEGIA de tarifa que le llega por el constructor (Strategy).
public class CotizacionEspacio implements Cotizacion {

    private final Espacio espacio;
    private final Franja franja;
    private final EstrategiaTarifa tarifa;

    public CotizacionEspacio(Espacio espacio, Franja franja, EstrategiaTarifa tarifa) {
        this.espacio = espacio;
        this.franja = franja;
        this.tarifa = tarifa;
    }

    @Override
    public String descripcion() {
        return espacio.getNombre() + " " + franja.horas() + " h (" + tarifa.nombre() + ")";
    }

    @Override
    public int precio() {
        return tarifa.calcular(espacio, franja);
    }
}
