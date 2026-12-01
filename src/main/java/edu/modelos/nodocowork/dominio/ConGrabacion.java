package edu.modelos.nodocowork.dominio;

// ConGrabacion.java
// DECORATOR CONCRETO: agrega la grabacion en video de la reunion o el evento.
public class ConGrabacion extends ServicioAdicional {

    public ConGrabacion(Cotizacion cotizacion) {
        super(cotizacion);
    }

    @Override
    public String descripcion() {
        return super.descripcion() + " + grabacion";
    }

    @Override
    public int precio() {
        return super.precio() + 60000;
    }
}
