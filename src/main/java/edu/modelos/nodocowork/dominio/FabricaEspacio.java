package edu.modelos.nodocowork.dominio;

// FabricaEspacio.java
// CREADOR del patron Factory Method.
//
// Idea: esta clase define el flujo COMUN para dar de alta un espacio (revisar los datos,
// crearlo y dejar constancia), pero deja que cada subclase decida QUE tipo de espacio
// concreto se crea. Quien arma el catalogo (la configuracion) nunca escribe "new Auditorio(...)".
public abstract class FabricaEspacio {

    // FACTORY METHOD: cada fabrica concreta lo implementa y devuelve su tipo de espacio.
    // (protected: solo lo usan esta clase y sus hijas.)
    protected abstract Espacio crearEspacio(String codigo, String nombre);

    // Operacion comun a todas las fabricas. Llama a crearEspacio() SIN saber cual tipo va a salir.
    public Espacio crear(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El espacio necesita codigo y nombre");
        }
        Espacio espacio = crearEspacio(codigo.trim().toUpperCase(), nombre.trim());
        System.out.println("[Fabrica] Espacio creado: " + espacio.getCodigo()
                + " " + espacio.getNombre() + " (" + espacio.getTipo() + ")");
        return espacio;
    }
}
