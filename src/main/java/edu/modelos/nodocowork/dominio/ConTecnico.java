package edu.modelos.nodocowork.dominio;

// ConTecnico.java
// DECORATOR CONCRETO: agrega un tecnico de apoyo (sonido, conexion, pantallas).
public class ConTecnico extends ServicioAdicional {

    public ConTecnico(Cotizacion cotizacion) {
        super(cotizacion);
    }

    @Override
    public String descripcion() {
        return super.descripcion() + " + tecnico de apoyo";
    }

    @Override
    public int precio() {
        return super.precio() + 45000;
    }
}
