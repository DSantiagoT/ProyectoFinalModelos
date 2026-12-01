package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// CatalogoEspacios.java
// Guarda en memoria los espacios que se pueden reservar, en el orden en que se agregan.
// Su unica responsabilidad es saber que espacios hay y encontrarlos por codigo.
public class CatalogoEspacios {

    // codigo del espacio (en mayusculas) -> el espacio
    private final Map<String, Espacio> espacios = new LinkedHashMap<>();

    public void agregar(Espacio espacio) {
        if (espacios.containsKey(espacio.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un espacio con codigo " + espacio.getCodigo());
        }
        espacios.put(espacio.getCodigo(), espacio);
    }

    public Espacio buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el espacio");
        }
        Espacio espacio = espacios.get(codigo.trim().toUpperCase());
        if (espacio == null) {
            throw new NoEncontradoException("Espacio no existe: " + codigo);
        }
        return espacio;
    }

    public List<Espacio> listar() {
        return new ArrayList<>(espacios.values());
    }
}
