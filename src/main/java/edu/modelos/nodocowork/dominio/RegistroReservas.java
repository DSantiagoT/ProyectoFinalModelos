package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// RegistroReservas.java
// Guarda las reservas en memoria (no hay base de datos) y les asigna su numero.
public class RegistroReservas {

    private final Map<Integer, Reserva> reservas = new LinkedHashMap<>();
    private int ultimoId = 0;

    // Guarda la reserva y le asigna el siguiente numero. La fachada lo llama DESPUES de
    // validar: asi una reserva rechazada no gasta un numero (igual que en el taller de creacionales).
    public void guardar(Reserva reserva) {
        ultimoId++;
        reserva.asignarId(ultimoId);
        reservas.put(ultimoId, reserva);
    }

    public Reserva buscar(int id) {
        Reserva reserva = reservas.get(id);
        if (reserva == null) {
            throw new NoEncontradoException("Reserva no existe: " + id);
        }
        return reserva;
    }

    public List<Reserva> listar() {
        return new ArrayList<>(reservas.values());
    }

    // true si alguna reserva del mismo espacio, que todavia OCUPE el espacio, se cruza con la franja.
    // Quien decide si una reserva ocupa el espacio es su estado (una cancelada no ocupa).
    public boolean hayCruce(Espacio espacio, Franja franja) {
        for (Reserva reserva : reservas.values()) {
            boolean mismoEspacio = reserva.getEspacio().getCodigo().equals(espacio.getCodigo());
            if (mismoEspacio && reserva.ocupaEspacio() && reserva.getFranja().seCruzaCon(franja)) {
                return true;
            }
        }
        return false;
    }
}
