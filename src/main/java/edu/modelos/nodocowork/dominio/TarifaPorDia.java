package edu.modelos.nodocowork.dominio;

// TarifaPorDia.java
// ESTRATEGIA CONCRETA: pase de dia. Se paga un valor fijo igual a 6 horas, sin importar
// cuantas horas se usen ese dia. Le conviene a quien se queda mas de 6 horas.
public class TarifaPorDia implements EstrategiaTarifa {

    private static final int HORAS_QUE_SE_COBRAN = 6;

    @Override
    public String nombre() {
        return "por dia";
    }

    @Override
    public int calcular(Espacio espacio, Franja franja) {
        return espacio.getTarifaHora() * HORAS_QUE_SE_COBRAN;
    }
}
