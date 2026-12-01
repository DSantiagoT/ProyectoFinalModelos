package edu.modelos.nodocowork.dominio;

// TarifaPorHora.java
// ESTRATEGIA CONCRETA: la tarifa normal. Se paga cada hora al precio del tipo de espacio.
public class TarifaPorHora implements EstrategiaTarifa {

    @Override
    public String nombre() {
        return "por hora";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        return espacio.getTarifaHora() * franja.horas();
    }
}
