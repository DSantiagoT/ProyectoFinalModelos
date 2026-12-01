package edu.modelos.nodocowork.dominio;

// FabricaAuditorio.java
// CREADOR CONCRETO: agregar un tipo de espacio nuevo significa agregar una pareja de clases
// (el espacio y su fabrica) sin modificar ninguna de las que ya existen.
public class FabricaAuditorio extends FabricaEspacio {

    @Override
    protected Espacio crearEspacio(String codigo, String nombre) {
        return new Auditorio(codigo, nombre);
    }
}
