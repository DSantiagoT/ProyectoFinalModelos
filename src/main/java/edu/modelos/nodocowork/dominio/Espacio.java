package edu.modelos.nodocowork.dominio;

// Espacio.java
// PRODUCTO del Factory Method: todo lo que se puede reservar en NodoCowork.
// Cada tipo de espacio (escritorio, sala, auditorio) es una subclase con SUS propias reglas:
// capacidad, tarifa por hora y horas minimas de reserva.
// Es una clase abstracta (y no una interfaz) porque todos comparten codigo y nombre.
public abstract class Espacio {

    private final String codigo;
    private final String nombre;

    protected Espacio(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    // Lo que cambia de un tipo a otro: cada subclase responde a su manera.
    public abstract String getTipo();

    public abstract int getCapacidad();

    // Precio de una hora en pesos colombianos (int, como en la cafeteria: sin decimales).
    public abstract int getTarifaHora();

    public abstract int getHorasMinimas();
}
