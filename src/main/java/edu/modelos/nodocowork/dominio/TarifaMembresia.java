package edu.modelos.nodocowork.dominio;

// TarifaMembresia.java
// ESTRATEGIA CONCRETA: los miembros (clientes con membresia mensual) pagan el 70% de la
// tarifa por hora. Es la unica tarifa que solo pueden usar los miembros.
public class TarifaMembresia implements EstrategiaTarifa {

    @Override
    public String nombre() {
        return "membresia";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        // Se multiplica primero y se divide al final (enteros, sin decimales).
        return espacio.getTarifaHora() * franja.horas() * 70 / 100;
    }

    @Override
    public boolean soloMiembros() {
        return true;
    }
}
