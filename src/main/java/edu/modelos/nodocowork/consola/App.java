package edu.modelos.nodocowork.consola;

import edu.modelos.nodocowork.dominio.AdaptadorPasarela;
import edu.modelos.nodocowork.dominio.AvisoAdministrador;
import edu.modelos.nodocowork.dominio.CatalogoEspacios;
import edu.modelos.nodocowork.dominio.ConCafe;
import edu.modelos.nodocowork.dominio.ConGrabacion;
import edu.modelos.nodocowork.dominio.ConProyector;
import edu.modelos.nodocowork.dominio.ConTecnico;
import edu.modelos.nodocowork.dominio.CorreoCliente;
import edu.modelos.nodocowork.dominio.CoworkFachada;
import edu.modelos.nodocowork.dominio.Espacio;
import edu.modelos.nodocowork.dominio.EventoReserva;
import edu.modelos.nodocowork.dominio.FabricaAuditorio;
import edu.modelos.nodocowork.dominio.FabricaEscritorio;
import edu.modelos.nodocowork.dominio.FabricaEspacio;
import edu.modelos.nodocowork.dominio.FabricaSala;
import edu.modelos.nodocowork.dominio.Franja;
import edu.modelos.nodocowork.dominio.RegistroReservas;
import edu.modelos.nodocowork.dominio.Reserva;
import edu.modelos.nodocowork.dominio.ResumenReservas;
import edu.modelos.nodocowork.dominio.SolicitudReserva;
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
import java.time.LocalDate;
import java.util.List;

// App.java
// PRUEBA DEL DOMINIO EN CONSOLA (paso 2 del metodo de las guias): Java puro, sin Spring.
// Aqui se hace "a mano" lo mismo que despues hace CoworkConfig en la version web:
// crear las piezas, conectarlas y usarlas. Si algo falla aqui, no habra curl que lo arregle.
//
// Como ejecutarlo:
//   - VS Code: abrir este archivo y pulsar "Run" encima del main.
//   - Terminal:  ./mvnw compile   y luego   java -cp target/classes edu.modelos.nodocowork.consola.App
public class App {

    // Una fecha cualquiera que cae en martes (para no chocar con la regla del domingo).
    private static final LocalDate MARTES = LocalDate.of(2026, 12, 1);

    public static void main(String[] args) {

        // ===================== ENSAMBLAJE =====================
        System.out.println("=== Ensamblaje: espacios creados con las fabricas (Factory Method) ===");
        CatalogoEspacios catalogo = new CatalogoEspacios();
        FabricaEspacio escritorios = new FabricaEscritorio();
        FabricaEspacio salas = new FabricaSala();
        FabricaEspacio auditorios = new FabricaAuditorio();
        catalogo.agregar(escritorios.crear("E-01", "Escritorio Ventana"));
        catalogo.agregar(escritorios.crear("E-02", "Escritorio Jardin"));
        catalogo.agregar(salas.crear("S-01", "Sala Andes"));
        catalogo.agregar(salas.crear("S-02", "Sala Caribe"));
        catalogo.agregar(auditorios.crear("A-01", "Auditorio Principal"));

        RegistroReservas registro = new RegistroReservas();

        // Cadena de validaciones (Chain of Responsibility): horario -> aforo -> duracion -> membresia -> cruce
        ValidadorReserva validaciones = new ValidadorHorario(7, 19);
        validaciones.encadenar(new ValidadorAforo())
                .encadenar(new ValidadorDuracion())
                .encadenar(new ValidadorMembresia())
                .encadenar(new ValidadorDisponibilidad(registro));

        // La pasarela externa envuelta en su adaptador (Adapter)
        AdaptadorPasarela pagos = new AdaptadorPasarela(new PasarelaPagosExterna());

        // La fachada (Facade) con sus tarifas (Strategy), servicios (Decorator) y observadores (Observer)
        CoworkFachada nodo = new CoworkFachada(catalogo, registro, validaciones, pagos);
        nodo.registrarTarifa("hora", new TarifaPorHora());
        nodo.registrarTarifa("dia", new TarifaPorDia());
        nodo.registrarTarifa("membresia", new TarifaMembresia());
        nodo.registrarServicio("proyector", ConProyector::new);
        nodo.registrarServicio("cafe", ConCafe::new);
        nodo.registrarServicio("grabacion", ConGrabacion::new);
        nodo.registrarServicio("tecnico", ConTecnico::new);
        ResumenReservas resumen = new ResumenReservas();
        nodo.suscribir(resumen);
        nodo.suscribir(new AvisoAdministrador());
        nodo.suscribir(new CorreoCliente());

        // ===================== USO =====================
        System.out.println();
        System.out.println("=== F1: espacios ===");
        for (Espacio e : nodo.listarEspacios()) {
            System.out.println(e.getCodigo() + " | " + e.getNombre() + " | " + e.getTipo()
                    + " | capacidad " + e.getCapacidad() + " | $" + e.getTarifaHora() + "/hora");
        }

        System.out.println();
        System.out.println("=== F2: reservas exitosas ===");
        // Sala Andes de 9 a 12, por hora, con proyector y cafe: 3 x 50000 + 25000 + 30000 = 205000
        Reserva r1 = nodo.crearReserva(new SolicitudReserva("S-01", new Franja(MARTES, 9, 12),
                "Ana Torres", false, 6, "hora", List.of("proyector", "cafe"), "Reunion de equipo"));
        mostrar(r1);
        // Escritorio con pase de dia: 12000 x 6 = 72000 (opcionales en null: quedan por defecto)
        Reserva r2 = nodo.crearReserva(new SolicitudReserva("E-01", new Franja(MARTES, 8, 18),
                "Luis Perez", null, null, "dia", null, null));
        mostrar(r2);
        // Un miembro en el auditorio: 2 x 200000 x 70% = 280000, + grabacion 60000 + tecnico 45000 = 385000
        Reserva r3 = nodo.crearReserva(new SolicitudReserva("A-01", new Franja(MARTES, 14, 16),
                "Empresa Andina", true, 50, "membresia", List.of("grabacion", "tecnico"), null));
        mostrar(r3);

        System.out.println();
        System.out.println("=== F2: errores (no se guardan ni gastan numero) ===");
        intentar(nodo, new SolicitudReserva("S-01", new Franja(MARTES, 10, 11),
                "Marta", false, 2, "hora", null, null));                                // se cruza con r1
        intentar(nodo, new SolicitudReserva("E-02", new Franja(MARTES, 9, 10),
                "Grupo", false, 3, "hora", null, null));                                // aforo
        intentar(nodo, new SolicitudReserva("S-02", new Franja(MARTES, 18, 20),
                "Tarde", false, 2, "hora", null, null));                                // horario
        intentar(nodo, new SolicitudReserva("S-02", new Franja(LocalDate.of(2026, 12, 6), 9, 10),
                "Domingo", false, 2, "hora", null, null));                              // domingo
        intentar(nodo, new SolicitudReserva("A-01", new Franja(MARTES, 9, 10),
                "Corto", false, 20, "hora", null, null));                               // minimo 2 h
        intentar(nodo, new SolicitudReserva("S-02", new Franja(MARTES, 9, 10),
                "No miembro", false, 2, "membresia", null, null));                      // membresia
        intentar(nodo, new SolicitudReserva("S-02", new Franja(MARTES, 9, 10),
                "Pide pizza", false, 2, "hora", List.of("pizza"), null));               // servicio
        intentar(nodo, new SolicitudReserva("X-99", new Franja(MARTES, 9, 10),
                "Perdido", false, 1, "hora", null, null));                              // espacio

        System.out.println();
        System.out.println("=== F1: disponibilidad ===");
        System.out.println("S-01 de 10 a 11 disponible? " + nodo.estaDisponible("S-01", new Franja(MARTES, 10, 11)));
        System.out.println("S-01 de 12 a 14 disponible? " + nodo.estaDisponible("S-01", new Franja(MARTES, 12, 14)));

        System.out.println();
        System.out.println("=== F4 y F5: transiciones de estado y pago (State + Adapter) ===");
        intentarPagar(nodo, r1.getId(), "4111111111111111");         // pendiente: no se puede pagar
        nodo.confirmar(r1.getId());
        intentarPagar(nodo, r1.getId(), "4111111111110000");         // pasarela: fondos insuficientes
        intentarPagar(nodo, r1.getId(), "4111 1111 1111 1111");      // aprobado -> FINALIZADA
        mostrar(nodo.buscarReserva(r1.getId()));
        intentarConfirmar(nodo, r1.getId());                          // finalizada: no se puede

        nodo.cancelar(r2.getId());
        intentarConfirmar(nodo, r2.getId());                          // cancelada: no se puede
        System.out.println("E-01 queda libre al cancelar? " + nodo.estaDisponible("E-01", new Franja(MARTES, 9, 10)));

        System.out.println();
        System.out.println("=== F6: resumen (alimentado por el Observer) ===");
        System.out.println("Creadas: " + resumen.cantidad(EventoReserva.CREADA)
                + " | confirmadas: " + resumen.cantidad(EventoReserva.CONFIRMADA)
                + " | canceladas: " + resumen.cantidad(EventoReserva.CANCELADA)
                + " | pagadas: " + resumen.cantidad(EventoReserva.PAGADA)
                + " | ingresos: $" + resumen.getIngresos());
    }

    private static void mostrar(Reserva r) {
        System.out.println("Reserva #" + r.getId() + " [" + r.getEstado() + "] " + r.getDetalle()
                + " | " + r.getFranja() + " | " + r.getCliente() + " | $" + r.getPrecio()
                + (r.getReferenciaPago() == null ? "" : " | pago " + r.getReferenciaPago()));
    }

    // Cada metodo "intentar..." hace la operacion y, si el dominio la rechaza, muestra el motivo.
    // (En la version web, ese try/catch lo reemplaza ManejadorErrores.)
    private static void intentar(CoworkFachada nodo, SolicitudReserva solicitud) {
        try {
            nodo.crearReserva(solicitud);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void intentarPagar(CoworkFachada nodo, int id, String tarjeta) {
        try {
            nodo.pagar(id, tarjeta);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void intentarConfirmar(CoworkFachada nodo, int id) {
        try {
            nodo.confirmar(id);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
