package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

// Reserva.java
// Un espacio, en una franja, para un cliente, con servicios adicionales opcionales.
//
// Aqui viven DOS patrones:
//   - BUILDER (la clase interna Reserva.Builder): una reserva tiene muchos datos y varios son
//     opcionales (asistentes, servicios, notas...). En vez de un constructor con 10 parametros,
//     se arma paso a paso y el Builder pone los valores por defecto y revisa los obligatorios.
//     El constructor de Reserva es PRIVADO: la unica forma de obtener una Reserva es el Builder.
//   - STATE (el contexto): la reserva guarda su estado actual y le DELEGA confirmar, cancelar
//     y pagar. Asi no hay un "if (estado == ...)" en ningun lado.
public class Reserva {

    private int id;                          // lo asigna RegistroReservas al guardar
    private final Espacio espacio;
    private final Franja franja;
    private final String cliente;
    private final boolean miembro;
    private final int asistentes;
    private final EstrategiaTarifa tarifa;
    private final List<String> servicios;
    private final Cotizacion cotizacion;     // precio y detalle (Strategy + Decorator)
    private final String notas;

    // STATE: toda reserva nueva empieza pendiente.
    private EstadoReserva estado = new Pendiente();

    private Pago pago;                       // null hasta que se pague

    // PRIVADO: solo el Builder (que esta dentro de esta clase) puede llamarlo.
    private Reserva(Builder builder) {
        this.espacio = builder.espacio;
        this.franja = builder.franja;
        this.cliente = builder.cliente;
        this.miembro = builder.miembro;
        this.asistentes = builder.asistentes;
        this.tarifa = builder.tarifa;
        this.servicios = List.copyOf(builder.servicios);
        this.cotizacion = builder.cotizacion;
        this.notas = builder.notas;
    }

    // --- STATE: el contexto delega todo lo que depende del estado ---

    public void confirmar() {
        estado.confirmar(this);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    public void pagar(ProcesadorPago procesador, String tarjeta) {
        this.pago = estado.pagar(this, procesador, tarjeta);
    }

    // Una reserva cancelada no bloquea el espacio; las demas si. Lo decide el estado.
    public boolean ocupaEspacio() {
        return estado.ocupaEspacio();
    }

    // Sin "public": solo los estados (mismo paquete) provocan las transiciones.
    void setEstado(EstadoReserva nuevo) {
        System.out.println("  [Estado] Reserva #" + id + ": " + estado.nombre() + " -> " + nuevo.nombre());
        this.estado = nuevo;
    }

    // Sin "public": solo RegistroReservas asigna el numero, DESPUES de validar.
    void asignarId(int id) {
        this.id = id;
    }

    // --- Consultas ---

    public int getId() {
        return id;
    }

    public Espacio getEspacio() {
        return espacio;
    }

    public Franja getFranja() {
        return franja;
    }

    public String getCliente() {
        return cliente;
    }

    public boolean esMiembro() {
        return miembro;
    }

    public int getAsistentes() {
        return asistentes;
    }

    public EstrategiaTarifa getTarifa() {
        return tarifa;
    }

    public List<String> getServicios() {
        return servicios;
    }

    public String getNotas() {
        return notas;
    }

    public String getEstado() {
        return estado.nombre();
    }

    public int getPrecio() {
        return cotizacion.precio();
    }

    public String getDetalle() {
        return cotizacion.descripcion();
    }

    public String getReferenciaPago() {
        return pago == null ? null : pago.referencia();
    }

    // =====================================================================================
    // BUILDER: arma la Reserva paso a paso. Cada metodo devuelve el propio Builder para
    // poder encadenar las llamadas: new Reserva.Builder().conEspacio(...).conCliente(...)...
    // =====================================================================================
    public static class Builder {

        // Obligatorios
        private Espacio espacio;
        private Franja franja;
        private String cliente;
        private EstrategiaTarifa tarifa;

        // Opcionales, con su valor por defecto
        private boolean miembro = false;
        private int asistentes = 1;
        private String notas = "";
        private final List<String> servicios = new ArrayList<>();
        private final List<Function<Cotizacion, Cotizacion>> decoradores = new ArrayList<>();

        // Lo calcula construir()
        private Cotizacion cotizacion;

        public Builder conEspacio(Espacio espacio) {
            this.espacio = espacio;
            return this;
        }

        public Builder conFranja(Franja franja) {
            this.franja = franja;
            return this;
        }

        public Builder conCliente(String cliente) {
            this.cliente = cliente;
            return this;
        }

        public Builder conTarifa(EstrategiaTarifa tarifa) {
            this.tarifa = tarifa;
            return this;
        }

        // Los opcionales aceptan null ("no lo enviaron") y en ese caso se deja el valor por defecto.
        public Builder comoMiembro(Boolean miembro) {
            if (miembro != null) {
                this.miembro = miembro;
            }
            return this;
        }

        public Builder conAsistentes(Integer asistentes) {
            if (asistentes != null) {
                this.asistentes = asistentes;
            }
            return this;
        }

        public Builder conNotas(String notas) {
            if (notas != null) {
                this.notas = notas.trim();
            }
            return this;
        }

        // Un servicio adicional: su nombre (para mostrarlo) y la "funcion" que envuelve la
        // cotizacion con el decorador correspondiente (por ejemplo ConProyector::new).
        public Builder agregarServicio(String nombre, Function<Cotizacion, Cotizacion> decorador) {
            servicios.add(nombre);
            decoradores.add(decorador);
            return this;
        }

        public Reserva construir() {
            // 1) Revisar los datos obligatorios
            if (espacio == null) {
                throw new IllegalArgumentException("Debe indicar el espacio");
            }
            if (franja == null) {
                throw new IllegalArgumentException("Debe indicar la franja");
            }
            if (cliente == null || cliente.isBlank()) {
                throw new IllegalArgumentException("Debe indicar el nombre del cliente");
            }
            if (tarifa == null) {
                throw new IllegalArgumentException("Debe indicar la tarifa");
            }
            if (asistentes < 1) {
                throw new IllegalArgumentException("Debe haber al menos 1 asistente");
            }
            cliente = cliente.trim();

            // 2) Armar el precio: el cobro base lo calcula la tarifa (Strategy) y cada servicio
            //    lo envuelve sumando lo suyo (Decorator): ConCafe( ConProyector( CotizacionEspacio ) )
            Cotizacion armada = new CotizacionEspacio(espacio, franja, tarifa);
            for (Function<Cotizacion, Cotizacion> decorador : decoradores) {
                armada = decorador.apply(armada);
            }
            this.cotizacion = armada;

            return new Reserva(this);
        }
    }
}
