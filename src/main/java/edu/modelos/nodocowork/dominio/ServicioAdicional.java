package edu.modelos.nodocowork.dominio;

// ServicioAdicional.java
// DECORATOR BASE: una Cotizacion que "envuelve" a otra Cotizacion.
//
// Dos cosas a notar (igual que ExtraBebida en la cafeteria):
//   1) Es una Cotizacion (implements Cotizacion): se puede envolver otra vez, y otra...
//   2) TIENE una Cotizacion (el atributo "cotizacion"): la que envuelve. Por defecto le delega todo.
// Los servicios concretos heredan de aqui y solo suman su texto y su precio.
public abstract class ServicioAdicional implements Cotizacion {

    // La cotizacion envuelta. Llega desde afuera por el constructor (agregacion).
    protected final Cotizacion cotizacion;

    protected ServicioAdicional(Cotizacion cotizacion) {
        this.cotizacion = cotizacion;
    }

    @Override
    public String descripcion() {
        return cotizacion.descripcion();
    }

    @Override
    public int precio() {
        return cotizacion.precio();
    }
}
