package edu.modelos.nodocowork.dominio;

// ConCafe.java
// DECORATOR CONCRETO: agrega la estacion de cafe durante la reserva.
public class ConCafe extends ServicioAdicional {

    public ConCafe(Cotizacion cotizacion) {
        super(cotizacion);
    }

    @Override
    public String descripcion() {
        return super.descripcion() + " + cafe";
    }

    @Override
    public int precio() {
        return super.precio() + 30000;
    }
}
