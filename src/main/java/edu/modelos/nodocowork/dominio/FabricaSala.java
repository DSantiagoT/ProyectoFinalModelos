package edu.modelos.nodocowork.dominio;

// FabricaSala.java
// CREADOR CONCRETO de salas de reuniones.
public class FabricaSala extends FabricaEspacio {

    @Override
    protected Espacio crearEspacio(String codigo, String nombre) {
        return new SalaReuniones(codigo, nombre);
    }
}
