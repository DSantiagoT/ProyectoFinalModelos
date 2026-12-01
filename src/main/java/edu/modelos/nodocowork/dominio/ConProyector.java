package edu.modelos.nodocowork.dominio;

// ConProyector.java
// DECORATOR CONCRETO: agrega el proyector. Suma texto a la descripcion y plata al precio.
public class ConProyector extends ServicioAdicional {

    public ConProyector(Cotizacion cotizacion) {
        super(cotizacion);
    }

    @Override
    public String descripcion() {
        return super.descripcion() + " + proyector";
    }

    @Override
    public int precio() {
        return super.precio() + 25000;
    }
}
