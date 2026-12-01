package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

// CoworkFachada.java
// FACADE: la UNICA puerta de entrada al dominio. Quien la usa (la consola o el controlador web)
// pide cosas simples: "crea esta reserva", "confirma la 3", "paga la 3 con esta tarjeta".
// No sabe nada de fabricas, tarifas, decoradores, validaciones, pasarelas ni avisos:
// la fachada coordina todas esas piezas por dentro.
//
// Igual que la Cafeteria de la guia, no tiene ningun "if" por tipo de espacio, tarifa o
// servicio: las tablas de tarifas y servicios reemplazan esos if. Los "if" que quedan solo
// revisan que lo que se pide exista.
public class CoworkFachada {

    // Piezas que llegan desde afuera por el constructor (agregacion): las arma la configuracion.
    private final CatalogoEspacios catalogo;
    private final RegistroReservas registro;
    private final ValidadorReserva validaciones;       // primer eslabon de la cadena
    private final ProcesadorPago procesadorPago;       // el adaptador de la pasarela

    // Tabla de tarifas: nombre -> estrategia (Strategy).
    private final Map<String, EstrategiaTarifa> tarifas = new LinkedHashMap<>();

    // Tabla de servicios: nombre -> "funcion" que envuelve una Cotizacion con su decorador.
    // (ConProyector::new significa "usa el constructor de ConProyector", como en la cafeteria.)
    private final Map<String, Function<Cotizacion, Cotizacion>> servicios = new LinkedHashMap<>();

    // OBSERVER: los interesados en enterarse de lo que pasa con las reservas.
    private final List<ObservadorReserva> observadores = new ArrayList<>();

    public CoworkFachada(CatalogoEspacios catalogo, RegistroReservas registro,
                         ValidadorReserva validaciones, ProcesadorPago procesadorPago) {
        this.catalogo = catalogo;
        this.registro = registro;
        this.validaciones = validaciones;
        this.procesadorPago = procesadorPago;
    }

    // --- Registro de piezas (lo usa la configuracion al arrancar) ---
    // Agregar una tarifa o un servicio nuevo = una clase nueva + UNA linea en la configuracion.

    public void registrarTarifa(String nombre, EstrategiaTarifa tarifa) {
        tarifas.put(nombre.toLowerCase(), tarifa);
    }

    public void registrarServicio(String nombre, Function<Cotizacion, Cotizacion> servicio) {
        servicios.put(nombre.toLowerCase(), servicio);
    }

    public void suscribir(ObservadorReserva observador) {
        observadores.add(observador);
    }

    // --- F1: espacios y disponibilidad ---

    public synchronized List<Espacio> listarEspacios() {
        return catalogo.listar();
    }

    // true si ninguna reserva activa de ese espacio se cruza con la franja.
    // (El horario de atencion y el aforo se revisan al reservar, en la cadena de validaciones.)
    public synchronized boolean estaDisponible(String codigoEspacio, Franja franja) {
        Espacio espacio = catalogo.buscar(codigoEspacio);
        return !registro.hayCruce(espacio, franja);
    }

    // --- F2: crear una reserva ---
    // "synchronized": Spring atiende varias peticiones al mismo tiempo. Sin esto, dos reservas
    // simultaneas del mismo espacio podrian pasar las dos la validacion de cruce (es la
    // pregunta dificil del final de la guia de la cafeteria).
    public synchronized Reserva crearReserva(SolicitudReserva solicitud) {

        // 1) Buscar el espacio y la tarifa que nombra la solicitud
        Espacio espacio = catalogo.buscar(solicitud.espacio());
        EstrategiaTarifa tarifa = buscarTarifa(solicitud.tarifa());

        // 2) Armar la reserva paso a paso (Builder). Lo que no venga queda con su valor por defecto.
        Reserva.Builder builder = new Reserva.Builder()
                .conEspacio(espacio)
                .conFranja(solicitud.franja())
                .conCliente(solicitud.cliente())
                .comoMiembro(solicitud.miembro())
                .conAsistentes(solicitud.asistentes())
                .conTarifa(tarifa)                                   // Strategy
                .conNotas(solicitud.notas());
        for (String nombre : solicitud.servicios()) {
            Function<Cotizacion, Cotizacion> servicio = buscarServicio(nombre);
            builder.agregarServicio(nombre.toLowerCase(), servicio);             // Decorator
        }
        Reserva reserva = builder.construir();

        // 3) Pasarla por la cadena de validaciones (Chain of Responsibility).
        //    Si alguna regla falla, se lanza la excepcion y no se guarda nada ni se avisa a nadie.
        validaciones.validar(reserva);

        // 4) Guardarla (aqui recibe su numero) y avisar (Observer)
        registro.guardar(reserva);
        avisar(EventoReserva.CREADA, reserva);
        return reserva;
    }

    // --- F3: consultar ---

    public synchronized Reserva buscarReserva(int id) {
        return registro.buscar(id);
    }

    public synchronized List<Reserva> listarReservas() {
        return registro.listar();
    }

    // --- F4: confirmar y cancelar (State decide si se puede) ---

    public synchronized Reserva confirmar(int id) {
        Reserva reserva = registro.buscar(id);
        reserva.confirmar();
        avisar(EventoReserva.CONFIRMADA, reserva);
        return reserva;
    }

    public synchronized Reserva cancelar(int id) {
        Reserva reserva = registro.buscar(id);
        reserva.cancelar();
        avisar(EventoReserva.CANCELADA, reserva);
        return reserva;
    }

    // --- F5: pagar (State decide si se puede; el Adapter habla con la pasarela) ---

    public synchronized Reserva pagar(int id, String tarjeta) {
        Reserva reserva = registro.buscar(id);
        if (tarjeta == null || tarjeta.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el numero de tarjeta");
        }
        reserva.pagar(procesadorPago, tarjeta);
        avisar(EventoReserva.PAGADA, reserva);
        return reserva;
    }

    // --- Ayudantes privados ---

    private EstrategiaTarifa buscarTarifa(String nombre) {
        EstrategiaTarifa tarifa = tarifas.get(nombre.toLowerCase());
        if (tarifa == null) {
            throw new IllegalArgumentException("Tarifa no existe: " + nombre + ". Opciones: " + tarifas.keySet());
        }
        return tarifa;
    }

    private Function<Cotizacion, Cotizacion> buscarServicio(String nombre) {
        Function<Cotizacion, Cotizacion> servicio = nombre == null ? null : servicios.get(nombre.toLowerCase());
        if (servicio == null) {
            throw new IllegalArgumentException("Servicio no existe: " + nombre + ". Opciones: " + servicios.keySet());
        }
        return servicio;
    }

    // OBSERVER: avisa a todos los suscritos.
    private void avisar(EventoReserva evento, Reserva reserva) {
        for (ObservadorReserva observador : observadores) {
            observador.alCambiar(evento, reserva);
        }
    }
}
