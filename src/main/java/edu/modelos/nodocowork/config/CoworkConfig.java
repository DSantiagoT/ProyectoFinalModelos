package edu.modelos.nodocowork.config;

import edu.modelos.nodocowork.dominio.AdaptadorPasarela;
import edu.modelos.nodocowork.dominio.AvisoAdministrador;
import edu.modelos.nodocowork.dominio.CatalogoEspacios;
import edu.modelos.nodocowork.dominio.ConCafe;
import edu.modelos.nodocowork.dominio.ConGrabacion;
import edu.modelos.nodocowork.dominio.ConProyector;
import edu.modelos.nodocowork.dominio.ConTecnico;
import edu.modelos.nodocowork.dominio.CorreoCliente;
import edu.modelos.nodocowork.dominio.CoworkFachada;
import edu.modelos.nodocowork.dominio.FabricaAuditorio;
import edu.modelos.nodocowork.dominio.FabricaEscritorio;
import edu.modelos.nodocowork.dominio.FabricaEspacio;
import edu.modelos.nodocowork.dominio.FabricaSala;
import edu.modelos.nodocowork.dominio.ProcesadorPago;
import edu.modelos.nodocowork.dominio.RegistroReservas;
import edu.modelos.nodocowork.dominio.ResumenReservas;
import edu.modelos.nodocowork.dominio.TarifaMembresia;
import edu.modelos.nodocowork.dominio.TarifaPorDia;
import edu.modelos.nodocowork.dominio.TarifaPorHora;
import edu.modelos.nodocowork.dominio.ValidadorAforo;
import edu.modelos.nodocowork.dominio.ValidadorDisponibilidad;
import edu.modelos.nodocowork.dominio.ValidadorDuracion;
import edu.modelos.nodocowork.dominio.ValidadorHorario;
import edu.modelos.nodocowork.dominio.ValidadorMembresia;
import edu.modelos.nodocowork.dominio.ValidadorReserva;
import edu.modelos.nodocowork.externo.PasarelaPagosExterna;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// ESTA CLASE ES EL "ENSAMBLAJE" (reemplaza la primera mitad del main de App.java).
// Crea las piezas del dominio y las conecta, con la misma logica que en la consola,
// pero Spring ejecuta estos metodos por nosotros al arrancar.
//
// @Configuration: marca la clase como "libro de recetas" de Spring.
// @Bean: "ejecuta este metodo UNA vez, guarda el objeto que devuelve y entregaselo a quien
// lo pida". Los PARAMETROS de un metodo @Bean los entrega Spring (inyeccion de dependencias).
@Configuration
public class CoworkConfig {

    // DATOS DE EJEMPLO: el enunciado pide crearlos aqui, en la configuracion, y no dentro del
    // dominio. 5 espacios de 3 tipos, creados con las fabricas (Factory Method).
    @Bean
    public CatalogoEspacios catalogoEspacios() {
        CatalogoEspacios catalogo = new CatalogoEspacios();
        FabricaEspacio escritorios = new FabricaEscritorio();
        FabricaEspacio salas = new FabricaSala();
        FabricaEspacio auditorios = new FabricaAuditorio();
        catalogo.agregar(escritorios.crear("E-01", "Escritorio Ventana"));
        catalogo.agregar(escritorios.crear("E-02", "Escritorio Jardin"));
        catalogo.agregar(salas.crear("S-01", "Sala Andes"));
        catalogo.agregar(salas.crear("S-02", "Sala Caribe"));
        catalogo.agregar(auditorios.crear("A-01", "Auditorio Principal"));
        return catalogo;
    }

    // Es un bean para poder COMPARTIRLO: el mismo registro lo usan la fachada y el
    // ValidadorDisponibilidad (si hubiera dos registros, la validacion de cruces no veria nada).
    @Bean
    public RegistroReservas registroReservas() {
        return new RegistroReservas();
    }

    // La cadena de validaciones (Chain of Responsibility). El orden se decide AQUI.
    // @Value lee el horario de application.properties (despues de ":" va el valor por defecto).
    @Bean
    public ValidadorReserva validaciones(RegistroReservas registro,
                                         @Value("${nodo.horario.apertura:7}") int apertura,
                                         @Value("${nodo.horario.cierre:19}") int cierre) {
        ValidadorReserva primero = new ValidadorHorario(apertura, cierre);
        primero.encadenar(new ValidadorAforo())
                .encadenar(new ValidadorDuracion())
                .encadenar(new ValidadorMembresia())
                .encadenar(new ValidadorDisponibilidad(registro));
        return primero;
    }

    // La pasarela externa envuelta en su adaptador (Adapter). Si cambiamos de proveedor de
    // pagos, solo cambia esta linea (y el adaptador nuevo).
    @Bean
    public ProcesadorPago procesadorPago() {
        return new AdaptadorPasarela(new PasarelaPagosExterna());
    }

    // El observador del resumen es un bean para que PUEDA COMPARTIRSE: el mismo ResumenReservas
    // que se suscribe a la fachada es el que lee ResumenController.
    @Bean
    public ResumenReservas resumenReservas() {
        return new ResumenReservas();
    }

    // La fachada (Facade) con todas sus piezas conectadas.
    @Bean
    public CoworkFachada coworkFachada(CatalogoEspacios catalogo, RegistroReservas registro,
                                       ValidadorReserva validaciones, ProcesadorPago procesadorPago,
                                       ResumenReservas resumen) {
        CoworkFachada fachada = new CoworkFachada(catalogo, registro, validaciones, procesadorPago);

        // Tarifas (Strategy). Una tarifa nueva = una clase nueva + UNA linea aqui.
        fachada.registrarTarifa("hora", new TarifaPorHora());
        fachada.registrarTarifa("dia", new TarifaPorDia());
        fachada.registrarTarifa("membresia", new TarifaMembresia());

        // Servicios adicionales (Decorator). Un servicio nuevo = una clase nueva + UNA linea aqui.
        fachada.registrarServicio("proyector", ConProyector::new);
        fachada.registrarServicio("cafe", ConCafe::new);
        fachada.registrarServicio("grabacion", ConGrabacion::new);
        fachada.registrarServicio("tecnico", ConTecnico::new);

        // Observadores (Observer). Un aviso nuevo = una clase nueva + UNA linea aqui.
        fachada.suscribir(resumen);
        fachada.suscribir(new AvisoAdministrador());
        fachada.suscribir(new CorreoCliente());

        return fachada;
    }
}
