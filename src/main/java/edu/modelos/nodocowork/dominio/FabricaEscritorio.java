package edu.modelos.nodocowork.dominio;

// FabricaEscritorio.java
// CREADOR CONCRETO: lo unico que lo diferencia de las demas fabricas es QUE espacio crea.
public class FabricaEscritorio extends FabricaEspacio {

    @Override
    protected Espacio crearEspacio(String codigo, String nombre) {
        return new Escritorio(codigo, nombre);
    }
}
