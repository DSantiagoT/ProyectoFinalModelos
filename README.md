# NodoCowork
## Integrantes: 

Alejandro Ruiz Gomez - 20242020134

Santiago Tellez - 20242020107

Nelson Navarro - 20242020116

Juan Gonzalez - 20241020089

# Proyecto final (caso A) de **Modelos de Programación**.

NodoCowork es una empresa ficticia que alquila espacios de trabajo por horas o por días: escritorios compartidos, salas de reuniones y un auditorio. Este proyecto es el servicio web para gestionar sus reservas. Con él se pueden consultar los espacios y su disponibilidad, reservar con servicios adicionales, cobrar con la tarifa que corresponda, confirmar o cancelar, pagar con una pasarela externa (simulada) y ver un resumen.

El dominio está hecho con **9 patrones de diseño en Java puro** y se expone como una **API REST con Spring Boot**. No hay base de datos: todo se guarda en memoria, así que al reiniciar el servidor se pierden las reservas.

## 1. Cómo ejecutarlo

Se necesita **Java 17 o superior** (revisar con `java -version`). No hace falta instalar Maven porque el proyecto trae `mvnw`. Se probó con Java 17.0.18, Spring Boot 4.1.3 y Tomcat 11.

Desde la carpeta del proyecto (donde está `pom.xml`):

| Sistema | Comando |
|---|---|
| Windows CMD | `mvnw.cmd spring-boot:run` |
| Windows PowerShell | `.\mvnw.cmd spring-boot:run` |
| Linux / macOS | `./mvnw spring-boot:run` |

La primera vez se demora porque descarga Maven y las librerías. Está listo cuando aparece `Tomcat started on port 8080`, y desde ahí la API responde en `http://localhost:8080/api/...` (la raíz `localhost:8080` sola da 404 porque no hay página de inicio). En VS Code también se puede arrancar desde el **Spring Boot Dashboard** o con el botón **Run** encima del `main` de `NodocoworkApplication`.

Para compilar y correr el test automático: `mvnw.cmd clean package`.

### Versión de consola

`consola/App.java` prueba el dominio **sin Spring**: reservas exitosas, errores de validación, cambios de estado, pago rechazado y aprobado, y resumen. Es el paso 2 del método de las guías. Se corre con el botón **Run** encima de su `main`, o así:

```
mvnw.cmd compile
java -cp target/classes edu.modelos.nodocowork.consola.App
```

## 2. Estructura

```
nodocowork/
|-- README.md
|-- pruebas.http            las 27 pruebas de la API (extensión REST Client de VS Code)
|-- pruebas/                cuerpos JSON para curl y resultados.md con la evidencia
|-- docs/                   NodoCowork_Proyecto_Final.pdf (documento de la solución)
`-- src/main/java/edu/modelos/nodocowork/
    |-- NodocoworkApplication.java   arranque de Spring
    |-- dominio/    Java puro, SIN Spring: patrones y reglas de negocio
    |-- config/     CoworkConfig: crea y conecta los objetos y carga los datos de ejemplo
    |-- web/        controladores, DTO y manejador de errores
    |-- externo/    la pasarela de pago "de un tercero" (simulada, no se modifica)
    `-- consola/    App.java para probar el dominio en consola
```

El paquete `dominio` no importa nada de Spring. Se puede comprobar buscando `springframework` dentro de él (no debe salir nada):

- PowerShell: `Select-String -Path src\main\java\edu\modelos\nodocowork\dominio\*.java -Pattern springframework`
- Git Bash / Linux: `grep -r springframework src/main/java/edu/modelos/nodocowork/dominio`

## 3. Patrones

Son **9**: 2 creacionales, 3 estructurales y 4 de comportamiento. Las rutas de los archivos son relativas a `src/main/java/edu/modelos/nodocowork/`.

| # | Problema del sistema | Patrón | Clases que lo implementan | Archivo(s) |
|---|---|---|---|---|
| P1 | Una reserva tiene muchos datos y varios son opcionales (asistentes, servicios, notas, tipo de cliente) | **Builder** (creacional) | Builder: `Reserva.Builder`. Producto: `Reserva` (constructor privado) | `dominio/Reserva.java` |
| P2 | Cada tipo de espacio tiene capacidad, tarifa y mínimo de horas propios, y se agregarán más tipos | **Factory Method** (creacional) | Creador: `FabricaEspacio`. Creadores concretos: `FabricaEscritorio`, `FabricaSala`, `FabricaAuditorio`. Producto: `Espacio`. Productos concretos: `Escritorio`, `SalaReuniones`, `Auditorio` | `dominio/FabricaEspacio.java`, `dominio/FabricaEscritorio.java`, `dominio/FabricaSala.java`, `dominio/FabricaAuditorio.java`, `dominio/Espacio.java`, `dominio/Escritorio.java`, `dominio/SalaReuniones.java`, `dominio/Auditorio.java` |
| P4 | Los servicios adicionales se combinan libremente y cada uno cambia precio y descripción | **Decorator** (estructural) | Componente: `Cotizacion`. Componente concreto: `CotizacionEspacio`. Decorador base: `ServicioAdicional`. Decoradores: `ConProyector`, `ConCafe`, `ConGrabacion`, `ConTecnico` | `dominio/Cotizacion.java`, `dominio/CotizacionEspacio.java`, `dominio/ServicioAdicional.java`, `dominio/ConProyector.java`, `dominio/ConCafe.java`, `dominio/ConGrabacion.java`, `dominio/ConTecnico.java` |
| P5 | El cobro lo hace una pasarela externa cuyo formato no coincide con el nuestro | **Adapter** (estructural) | Objetivo: `ProcesadorPago`. Adaptador: `AdaptadorPasarela`. Adaptado: `PasarelaPagosExterna` (responde con `RespuestaTransaccion`) | `dominio/ProcesadorPago.java`, `dominio/AdaptadorPasarela.java`, `dominio/Pago.java`, `externo/PasarelaPagosExterna.java`, `externo/RespuestaTransaccion.java` |
| P6 | El cliente de la API no debe conocer disponibilidad, tarifas, validaciones, pagos ni avisos | **Facade** (estructural) | `CoworkFachada` | `dominio/CoworkFachada.java` |
| P9 | La tarifa se cobra distinto según el caso (por hora, por día, membresía) y debe poder cambiarse | **Strategy** (comportamiento) | Estrategia: `EstrategiaTarifa`. Concretas: `TarifaPorHora`, `TarifaPorDia`, `TarifaMembresia`. Contexto: `CotizacionEspacio` | `dominio/EstrategiaTarifa.java`, `dominio/TarifaPorHora.java`, `dominio/TarifaPorDia.java`, `dominio/TarifaMembresia.java` |
| P10 | Antes de crear una reserva hay varias validaciones (horario, aforo, duración, membresía, disponibilidad) que pueden variar | **Chain of Responsibility** (comportamiento) | Manejador: `ValidadorReserva`. Concretos: `ValidadorHorario`, `ValidadorAforo`, `ValidadorDuracion`, `ValidadorMembresia`, `ValidadorDisponibilidad` | `dominio/ValidadorReserva.java`, `dominio/ValidadorHorario.java`, `dominio/ValidadorAforo.java`, `dominio/ValidadorDuracion.java`, `dominio/ValidadorMembresia.java`, `dominio/ValidadorDisponibilidad.java` |
| P11 | La reserva pasa por estados (pendiente, confirmada, cancelada, finalizada) con transiciones permitidas distintas | **State** (comportamiento) | Contexto: `Reserva`. Estado: `EstadoReserva`. Concretos: `Pendiente`, `Confirmada`, `Cancelada`, `Finalizada` | `dominio/Reserva.java`, `dominio/EstadoReserva.java`, `dominio/Pendiente.java`, `dominio/Confirmada.java`, `dominio/Cancelada.java`, `dominio/Finalizada.java` |
| P12 | Varias partes deben enterarse cuando una reserva cambia (resumen, administrador, correo simulado) | **Observer** (comportamiento) | Sujeto: `CoworkFachada`. Observador: `ObservadorReserva`. Concretos: `ResumenReservas`, `AvisoAdministrador`, `CorreoCliente`. Evento: `EventoReserva` | `dominio/ObservadorReserva.java`, `dominio/ResumenReservas.java`, `dominio/AvisoAdministrador.java`, `dominio/CorreoCliente.java`, `dominio/EventoReserva.java` |

### Qué resuelve cada patrón y qué pasaría sin él

| Patrón | Qué hace aquí | Qué pasaría sin él |
|---|---|---|
| Builder | Arma la reserva paso a paso, pone los valores por defecto, revisa los datos obligatorios y arma el precio | Un constructor de 10 parámetros donde es fácil cruzar dos `int` (asistentes y horas), y los valores por defecto repetidos en la consola y en la web |
| Factory Method | Cada tipo de espacio trae sus reglas (capacidad, tarifa, mínimo de horas), que luego usan los validadores y las tarifas. La fábrica base tiene el flujo común de alta (validar, normalizar el código, registrar) | Quien crea espacios tendría que conocer cada subclase y repetir la validación. Un tipo nuevo obligaría a tocar ese código |
| Decorator | Cada servicio envuelve la cotización y le suma su precio y su texto. Se combinan en cualquier orden y cantidad | Una clase por combinación (`SalaConProyectorYCafe`...) o un `if` por servicio dentro del cálculo del precio |
| Adapter | Traduce pesos a centavos, el número de reserva a una referencia `NODO-00001` y los códigos de respuesta a excepciones | El dominio quedaría amarrado al formato de la pasarela, y cambiar de proveedor obligaría a tocar los estados y la fachada |
| Facade | Es la única puerta al dominio: los controladores y la consola solo le piden cosas simples | Los controladores tendrían que coordinar catálogo, builder, validaciones, pagos y avisos. Habría lógica de negocio en la capa web, repetida en la consola |
| Strategy | Cada forma de cobrar es una clase intercambiable que se escoge por nombre | Un `switch` por tipo de tarifa dentro del cálculo, que habría que editar con cada tarifa nueva |
| Chain of Responsibility | Cada regla vive en su clase y el orden de la cadena se decide en la configuración | Un método largo con todos los `if` de validación, que habría que editar para agregar, quitar o reordenar reglas |
| State | Cada estado decide qué acciones permite. Solo `Confirmada` llama a la pasarela | Varios `if (estado.equals("CANCELADA"))` repetidos en confirmar, cancelar y pagar, con el riesgo de olvidar un caso |
| Observer | La fachada avisa a todos los suscritos sin saber quiénes son | La fachada tendría que llamar directamente al resumen, al administrador y al correo, y habría que editarla para cada aviso nuevo |

### Cómo colaboran

- **F2, crear una reserva:** `CoworkFachada` busca el espacio en el catálogo (creado con las **fábricas**) y la tarifa en su tabla (**Strategy**). Con eso arma la reserva con el **Builder**, que calcula el precio: crea la `CotizacionEspacio` con la estrategia y la envuelve con un **decorador** por cada servicio. Luego la pasa por la **cadena** de validaciones, que usa las reglas propias de cada tipo de espacio y pregunta a la estrategia si es solo para miembros. Si todo pasa, la guarda y avisa a los **observadores**.
- **F4, confirmar o cancelar:** la fachada le pide la acción a la `Reserva` y esta se la delega a su **estado**. Si la transición no está permitida, el estado lanza una excepción (409). Si sale bien, se avisa a los observadores.
- **F5, pagar:** la reserva le delega el pago a su estado. Solo `Confirmada` cobra, a través del `ProcesadorPago` (**Adapter**). Si la pasarela aprueba, la reserva pasa a `Finalizada` y se avisa a los observadores.
- **F6, resumen:** `ResumenReservas` es uno de los **observadores**. Cuenta los eventos y suma los ingresos de cada pago.

### Cómo se extiende (sin editar la lógica existente)

| Cambio | Qué se agrega |
|---|---|
| Una tarifa nueva (por ejemplo, 20 % de descuento para estudiantes) | Una clase que implemente `EstrategiaTarifa` y una línea `fachada.registrarTarifa(...)` en `CoworkConfig` |
| Un servicio adicional nuevo (por ejemplo, impresión) | Una clase que extienda `ServicioAdicional` y una línea `fachada.registrarServicio(...)` en `CoworkConfig` |
| Un aviso nuevo | Una clase que implemente `ObservadorReserva` y una línea `fachada.suscribir(...)` en `CoworkConfig` |
| Una validación nueva | Una clase que extienda `ValidadorReserva` y un `.encadenar(...)` en `CoworkConfig` |
| Un tipo de espacio nuevo | La clase del espacio, su fábrica y una línea `catalogo.agregar(...)` en `CoworkConfig` |

## 4. Rutas

| Método | Ruta | Funcionalidad | Respuestas |
|---|---|---|---|
| GET | `/api/espacios` | F1 | 200 |
| GET | `/api/espacios/{codigo}/disponibilidad?fecha=2026-12-01&desde=9&hasta=12` | F1 | 200, 400, 404 |
| POST | `/api/reservas` | F2 | 201, 400, 404, 409 |
| GET | `/api/reservas` | (extra) | 200 |
| GET | `/api/reservas/{id}` | F3 | 200, 400, 404 |
| POST | `/api/reservas/{id}/confirmar` | F4 | 200, 400, 404, 409 |
| POST | `/api/reservas/{id}/cancelar` | F4 | 200, 400, 404, 409 |
| POST | `/api/reservas/{id}/pago` | F5 | 200, 400, 402, 404, 409 |
| GET | `/api/resumen` | F6 | 200 |

Los errores siempre vienen como `{"error": "..."}`. `ManejadorErrores` traduce cada excepción del dominio a su código:

| Código | Cuándo | Excepción |
|---|---|---|
| 400 | Datos inválidos: fuera de horario, supera el aforo, menos horas del mínimo, tarifa de miembros sin serlo, tarifa o servicio que no existe, faltan datos, JSON mal escrito, parámetro faltante o con tipo equivocado | `IllegalArgumentException` y las de Spring al leer la petición |
| 402 | La pasarela rechazó el pago | `PagoRechazadoException` |
| 404 | El espacio o la reserva no existen | `NoEncontradoException` |
| 409 | El espacio ya está reservado en esa franja, o el estado no permite la acción | `ConflictoException` |

Cuerpo de `POST /api/reservas`:

```json
{
  "espacio": "S-01",
  "fecha": "2026-12-01",
  "horaInicio": 9,
  "horaFin": 12,
  "cliente": "Ana Torres",
  "miembro": false,
  "asistentes": 6,
  "tarifa": "hora",
  "servicios": ["proyector", "cafe"],
  "notas": "Reunion de equipo"
}
```

`espacio`, `fecha`, `horaInicio`, `horaFin` y `cliente` son obligatorios. Si no se envían los demás, se usan estos valores: `miembro` false, `asistentes` 1, `tarifa` "hora", sin servicios y sin notas.

Cuerpo de `POST /api/reservas/{id}/pago`: `{"tarjeta": "4111111111111111"}`

### Pruebas

- **`pruebas.http`**: las 27 peticiones en orden, con el código esperado en cada comentario. Se ejecutan con la extensión REST Client de VS Code (botón **Send Request**) con el servidor recién arrancado.
- **curl**: los cuerpos están en `pruebas/`. Ejemplo: `curl -i -X POST -H "Content-Type: application/json" -d @pruebas/reserva-sala.json http://localhost:8080/api/reservas` (en PowerShell se escribe `curl.exe`).
- **Evidencia**: `pruebas/resultados.md` tiene la tabla con el código esperado y el obtenido de las 27 pruebas más 2 extra (todas coinciden), y el log del servidor donde se ven los patrones: `[Fabrica]`, `[Estado]`, `[Pasarela externa]`, `[Admin]` y `[Correo]`.

## 5. Diagrama de clases del dominio

Está dividido en **tres vistas** para que se pueda leer (son 47 clases). Una clase que aparece en dos vistas es la misma clase. No se dibujan las tres excepciones del dominio (`NoEncontradoException`, `ConflictoException`, `PagoRechazadoException`), que solo extienden `RuntimeException`.

Cómo se decidió cada flecha (igual que en el anexo del enunciado):

| Flecha | Significa | Ejemplo |
|---|---|---|
| `<\|--` | Herencia | `Confirmada` extiende `EstadoReserva` |
| `<\|..` | Implementa una interfaz | `TarifaPorHora` implementa `EstrategiaTarifa` |
| `*--` | Composición: la clase **crea** el objeto con `new` y lo guarda | `Reserva` crea su estado `Pendiente`; `Reserva.Builder` crea la `CotizacionEspacio` |
| `o--` | Agregación: la clase **recibe** el objeto (por el constructor o un método) y lo guarda | `CoworkFachada` recibe el catálogo, el registro, la cadena y el procesador de pago |
| `..>` | Dependencia: solo lo usa, lo crea sin guardarlo o lo devuelve | `FabricaEspacio` crea un `Espacio` y lo devuelve |

### Vista 1: la fachada y los avisos (Facade y Observer)

```mermaid
classDiagram
    direction LR
    class CoworkFachada {
        -tarifas : Map
        -servicios : Map
        -observadores : List
        +CoworkFachada(catalogo, registro, validaciones, procesadorPago)
        +registrarTarifa(nombre, tarifa)
        +registrarServicio(nombre, servicio)
        +suscribir(observador)
        +listarEspacios() List
        +estaDisponible(codigoEspacio, franja) boolean
        +crearReserva(solicitud) Reserva
        +buscarReserva(id) Reserva
        +listarReservas() List
        +confirmar(id) Reserva
        +cancelar(id) Reserva
        +pagar(id, tarjeta) Reserva
        -avisar(evento, reserva)
    }
    class CatalogoEspacios {
        -espacios : Map
        +agregar(espacio)
        +buscar(codigo) Espacio
        +listar() List
    }
    class RegistroReservas {
        -reservas : Map
        -ultimoId : int
        +guardar(reserva)
        +buscar(id) Reserva
        +listar() List
        +hayCruce(espacio, franja) boolean
    }
    class SolicitudReserva {
        <<record>>
        espacio : String
        franja : Franja
        cliente : String
        miembro : Boolean
        asistentes : Integer
        tarifa : String
        servicios : List
        notas : String
    }
    class Reserva
    class Espacio {
        <<abstract>>
    }
    class ValidadorReserva {
        <<abstract>>
        +validar(reserva)*
    }
    class ProcesadorPago {
        <<interface>>
        +cobrar(idReserva, montoPesos, tarjeta) Pago
    }
    class EstrategiaTarifa {
        <<interface>>
    }
    class ServicioAdicional {
        <<abstract>>
    }
    class ObservadorReserva {
        <<interface>>
        +alCambiar(evento, reserva)
    }
    class ResumenReservas {
        -conteo : Map
        -ingresos : int
        +cantidad(evento) int
        +getIngresos() int
    }
    class AvisoAdministrador
    class CorreoCliente
    class EventoReserva {
        <<enumeration>>
        CREADA
        CONFIRMADA
        CANCELADA
        PAGADA
    }

    CoworkFachada o-- CatalogoEspacios : recibe
    CoworkFachada o-- RegistroReservas : recibe
    CoworkFachada o-- ValidadorReserva : recibe el primer eslabon
    CoworkFachada o-- ProcesadorPago : recibe
    CoworkFachada o-- EstrategiaTarifa : tabla de tarifas
    CoworkFachada ..> ServicioAdicional : tabla de servicios
    CoworkFachada o-- ObservadorReserva : avisa a
    CoworkFachada ..> SolicitudReserva : recibe
    CoworkFachada ..> Reserva : arma con Reserva.Builder
    CatalogoEspacios o-- Espacio : guarda
    RegistroReservas o-- Reserva : guarda
    ObservadorReserva <|.. ResumenReservas
    ObservadorReserva <|.. AvisoAdministrador
    ObservadorReserva <|.. CorreoCliente
    ObservadorReserva ..> EventoReserva
```

### Vista 2: crear la reserva y calcular el precio (Factory Method, Builder, Strategy y Decorator)

```mermaid
classDiagram
    class Espacio {
        <<abstract>>
        -codigo : String
        -nombre : String
        +getCodigo() String
        +getNombre() String
        +getTipo()* String
        +getCapacidad()* int
        +getTarifaHora()* int
        +getHorasMinimas()* int
    }
    class Escritorio
    class SalaReuniones
    class Auditorio
    class FabricaEspacio {
        <<abstract>>
        #crearEspacio(codigo, nombre)* Espacio
        +crear(codigo, nombre) Espacio
    }
    class FabricaEscritorio
    class FabricaSala
    class FabricaAuditorio
    class Reserva {
        -id : int
        -cliente : String
        -miembro : boolean
        -asistentes : int
        -servicios : List
        -notas : String
        -Reserva(builder)
        +getPrecio() int
        +getDetalle() String
    }
    class Builder {
        <<Reserva.Builder>>
        +conEspacio(espacio) Builder
        +conFranja(franja) Builder
        +conCliente(cliente) Builder
        +conTarifa(tarifa) Builder
        +comoMiembro(miembro) Builder
        +conAsistentes(asistentes) Builder
        +conNotas(notas) Builder
        +agregarServicio(nombre, decorador) Builder
        +construir() Reserva
    }
    class Franja {
        <<record>>
        fecha : LocalDate
        horaInicio : int
        horaFin : int
        +de(fecha, horaInicio, horaFin)$ Franja
        +horas() int
        +seCruzaCon(otra) boolean
    }
    class EstrategiaTarifa {
        <<interface>>
        +nombre() String
        +calcular(espacio, franja) int
        +soloMiembros() boolean
    }
    class TarifaPorHora
    class TarifaPorDia
    class TarifaMembresia
    class Cotizacion {
        <<interface>>
        +descripcion() String
        +precio() int
    }
    class CotizacionEspacio
    class ServicioAdicional {
        <<abstract>>
        #cotizacion : Cotizacion
    }
    class ConProyector
    class ConCafe
    class ConGrabacion
    class ConTecnico

    Espacio <|-- Escritorio
    Espacio <|-- SalaReuniones
    Espacio <|-- Auditorio
    FabricaEspacio <|-- FabricaEscritorio
    FabricaEspacio <|-- FabricaSala
    FabricaEspacio <|-- FabricaAuditorio
    FabricaEspacio ..> Espacio : crea

    Builder ..> Reserva : construir()
    Builder *-- Cotizacion : crea y guarda
    Reserva o-- Espacio : recibe
    Reserva o-- Franja : recibe
    Reserva o-- EstrategiaTarifa : recibe
    Reserva o-- Cotizacion : precio y detalle

    EstrategiaTarifa <|.. TarifaPorHora
    EstrategiaTarifa <|.. TarifaPorDia
    EstrategiaTarifa <|.. TarifaMembresia

    Cotizacion <|.. CotizacionEspacio
    Cotizacion <|.. ServicioAdicional
    ServicioAdicional o-- Cotizacion : envuelve
    ServicioAdicional <|-- ConProyector
    ServicioAdicional <|-- ConCafe
    ServicioAdicional <|-- ConGrabacion
    ServicioAdicional <|-- ConTecnico
    CotizacionEspacio o-- EstrategiaTarifa : calcula el precio base
    CotizacionEspacio o-- Espacio
    CotizacionEspacio o-- Franja
```

`Builder` es la clase interna `Reserva.Builder` (está dentro de `Reserva.java`).

### Vista 3: validar, cambiar de estado y pagar (Chain of Responsibility, State y Adapter)

```mermaid
classDiagram
    class ValidadorReserva {
        <<abstract>>
        -siguiente : ValidadorReserva
        +encadenar(siguiente) ValidadorReserva
        +validar(reserva)*
        #pasarAlSiguiente(reserva)
    }
    class ValidadorHorario {
        -apertura : int
        -cierre : int
    }
    class ValidadorAforo
    class ValidadorDuracion
    class ValidadorMembresia
    class ValidadorDisponibilidad
    class RegistroReservas
    class Reserva {
        +confirmar()
        +cancelar()
        +pagar(procesador, tarjeta)
        +ocupaEspacio() boolean
        +getEstado() String
        ~setEstado(nuevo)
        ~asignarId(id)
    }
    class EstadoReserva {
        <<abstract>>
        +nombre()* String
        +ocupaEspacio() boolean
        +confirmar(reserva)
        +cancelar(reserva)
        +pagar(reserva, procesador, tarjeta) Pago
        #noPermitido(accion) ConflictoException
    }
    class Pendiente
    class Confirmada
    class Cancelada
    class Finalizada
    class ProcesadorPago {
        <<interface>>
        +cobrar(idReserva, montoPesos, tarjeta) Pago
    }
    class AdaptadorPasarela {
        -pasarela : PasarelaPagosExterna
        +cobrar(idReserva, montoPesos, tarjeta) Pago
    }
    class PasarelaPagosExterna {
        <<externo>>
        +procesarTransaccion(referenciaComercio, valorCentavos, moneda, numeroTarjeta) RespuestaTransaccion
    }
    class RespuestaTransaccion {
        <<record>>
        codigo : String
        idTransaccion : String
        mensaje : String
    }
    class Pago {
        <<record>>
        referencia : String
        monto : int
    }

    ValidadorReserva o-- ValidadorReserva : siguiente
    ValidadorReserva <|-- ValidadorHorario
    ValidadorReserva <|-- ValidadorAforo
    ValidadorReserva <|-- ValidadorDuracion
    ValidadorReserva <|-- ValidadorMembresia
    ValidadorReserva <|-- ValidadorDisponibilidad
    ValidadorReserva ..> Reserva : valida
    ValidadorDisponibilidad o-- RegistroReservas : recibe

    Reserva *-- EstadoReserva : crea Pendiente y guarda el estado
    Reserva o-- Pago : recibe al pagar
    EstadoReserva <|-- Pendiente
    EstadoReserva <|-- Confirmada
    EstadoReserva <|-- Cancelada
    EstadoReserva <|-- Finalizada
    EstadoReserva ..> Reserva : cambia su estado
    Confirmada ..> ProcesadorPago : cobra

    ProcesadorPago <|.. AdaptadorPasarela
    AdaptadorPasarela o-- PasarelaPagosExterna : recibe y traduce
    AdaptadorPasarela ..> Pago : crea
    PasarelaPagosExterna ..> RespuestaTransaccion : devuelve
```

`PasarelaPagosExterna` y `RespuestaTransaccion` están en el paquete `externo`, fuera del dominio, porque representan la librería de un tercero.

## 6. Diagrama de componentes

```mermaid
flowchart LR
    CL["Cliente HTTP<br/>(curl, navegador, REST Client)"]
    PR[("application.properties<br/>nodo.horario.apertura / cierre")]
    CON["consola/App.java<br/>(prueba del dominio sin Spring)"]
    subgraph APP["Aplicacion Spring Boot (NodocoworkApplication)"]
        WEB["Componente web<br/>EspacioController, ReservaController,<br/>ResumenController, DTO y ManejadorErrores"]
        CFG["Componente de configuracion<br/>CoworkConfig"]
        DOM["Componente de dominio<br/>CoworkFachada y los 9 patrones<br/>(sin Spring)"]
    end
    EXT["Pasarela de pagos externa<br/>paquete externo: PasarelaPagosExterna<br/>(simulada, no se modifica)"]

    CL -->|"HTTP + JSON<br/>(interfaz ofrecida: API REST /api/...)"| WEB
    WEB -->|"usa: CoworkFachada<br/>y ResumenReservas"| DOM
    CFG -.->|"crea y conecta los objetos<br/>y los datos de ejemplo"| DOM
    CFG -.->|"crea"| EXT
    PR -.->|"horario de atencion"| CFG
    DOM -->|"necesita: procesarTransaccion()<br/>(a traves de AdaptadorPasarela)"| EXT
    CON -->|"usa: CoworkFachada"| DOM
```

| Componente | Interfaz que ofrece | Lo que necesita |
|---|---|---|
| Web (`web/`) | La API REST `/api/...` en HTTP + JSON | `CoworkFachada` y `ResumenReservas` del dominio |
| Dominio (`dominio/`) | `CoworkFachada` (`crearReserva`, `confirmar`, `cancelar`, `pagar`, `listarEspacios`, `estaDisponible`...) y `ResumenReservas` | Un `ProcesadorPago`, que cumple `AdaptadorPasarela` hablando con la pasarela externa |
| Configuración (`config/`) | Los objetos ya creados y conectados (beans), con los datos de ejemplo | Las clases del dominio y de `externo`, y el horario de `application.properties` |
| Pasarela externa (`externo/`) | `procesarTransaccion(referencia, centavos, moneda, tarjeta)` | Nada |

La regla de arquitectura se ve en las flechas: **el dominio no depende de Spring**. La configuración lo ensambla, la web solo lo usa y la consola lo usa igual, sin Spring.

## 7. Reglas de negocio y decisiones de diseño

### Reglas de negocio

- **Horario de atención:** de lunes a sábado, de 7:00 a 19:00, por horas enteras. Se cambia en `application.properties` (`nodo.horario.apertura` y `nodo.horario.cierre`) sin tocar código.
- **Espacios de ejemplo** (se crean en `CoworkConfig` con las fábricas, no dentro del dominio):

| Código | Nombre | Tipo | Capacidad | Tarifa por hora | Mínimo |
|---|---|---|---|---|---|
| E-01 | Escritorio Ventana | Escritorio | 1 | $12.000 | 1 h |
| E-02 | Escritorio Jardin | Escritorio | 1 | $12.000 | 1 h |
| S-01 | Sala Andes | Sala de reuniones | 10 | $50.000 | 1 h |
| S-02 | Sala Caribe | Sala de reuniones | 10 | $50.000 | 1 h |
| A-01 | Auditorio Principal | Auditorio | 80 | $200.000 | 2 h |

- **Capacidad:** una reserva no puede tener más asistentes que la capacidad del espacio.
- **Sin cruces:** dos reservas activas del mismo espacio no se pueden solapar. Una reserva cancelada libera el espacio. 9-12 y 12-14 no se cruzan.
- **Tarifas:** `hora` = tarifa × horas. `dia` = valor fijo de 6 horas, sin importar cuántas se usen. `membresia` = 70 % de la tarifa por hora, solo para miembros.
- **Servicios adicionales:** `proyector` $25.000, `cafe` $30.000, `grabacion` $60.000, `tecnico` $45.000. Se pueden combinar.
- **Estados:** toda reserva empieza `PENDIENTE`.
  - `PENDIENTE` → confirmar → `CONFIRMADA`, o cancelar → `CANCELADA`
  - `CONFIRMADA` → pagar → `FINALIZADA`, o cancelar → `CANCELADA`
  - `CANCELADA` y `FINALIZADA` no permiten nada más.
- **Pago:** solo se paga una reserva confirmada. En la pasarela simulada, la tarjeta debe tener 16 dígitos (se aceptan espacios o guiones) y una tarjeta que termina en `0000` se rechaza por fondos insuficientes. Si el pago se rechaza, la reserva sigue `CONFIRMADA`.

### Decisiones de diseño

- **Disponibilidad como sub-recurso.** La ruta sugerida era solo `GET /api/espacios`. Agregamos `GET /api/espacios/{codigo}/disponibilidad`, porque la disponibilidad es información de un espacio concreto en una franja, y así la lista de espacios no cambia de forma según los parámetros.
- **"Disponible" quiere decir libre.** La consulta de disponibilidad solo revisa cruces con otras reservas. El horario, el aforo y la duración se revisan al reservar, en la cadena.
- **Códigos HTTP.** 402 para el pago rechazado (la petición está bien, pero el cobro no pasó). 409 para los cruces y las transiciones no permitidas, porque chocan con el estado actual. 404 también cuando el espacio del cuerpo de la reserva no existe.
- **FINALIZADA = pagada y cerrada.** No hay un proceso que finalice las reservas por tiempo, así que la reserva queda finalizada al pagarse.
- **El número de reserva se asigna al guardar.** Lo pone `RegistroReservas` después de pasar la cadena de validaciones, así que una reserva rechazada no gasta número.
- **El cobro vive en el estado `Confirmada`.** Si el estado cambiara antes de cobrar, un pago rechazado obligaría a devolver la reserva al estado anterior. Así, el cambio a `FINALIZADA` solo ocurre si la pasarela aprueba.
- **No usamos Singleton (P3).** El consecutivo vive en `RegistroReservas`, y hay uno solo porque `CoworkConfig` crea un único bean que comparten la fachada y `ValidadorDisponibilidad`. El horario se lee de `application.properties`. Un Singleton habría sido estado global que no resuelve nada nuevo y hace más difícil probar el dominio.
- **No usamos Proxy (P7).** No hay un calendario externo lento: la disponibilidad se consulta en memoria. Un proxy de caché aquí sería un patrón de adorno.
- **La pasarela está en su propio paquete (`externo`).** Representa una librería de un tercero que no podemos modificar. Solo `AdaptadorPasarela` la conoce.
- **`SolicitudReserva` y `Reserva.Builder`.** La solicitud es lo que pide el cliente, en texto (códigos de espacio, nombres de tarifa y de servicio). El builder arma la reserva de verdad con los objetos ya resueltos.
- **`synchronized` en la fachada.** Spring atiende varias peticiones a la vez, y así dos reservas simultáneas del mismo espacio no pueden pasar las dos la validación de cruces.
- **Precios en pesos enteros (`int`).** Igual que en la guía de la cafetería. El porcentaje de la membresía se multiplica antes de dividir para no perder valor.

### Revisión de antipatrones y SOLID

- **God Object:** `CoworkFachada` coordina pero no calcula nada. El precio está en las estrategias y los decoradores, las reglas en los validadores y las transiciones en los estados.
- **`if` por tipo:** no hay `if` ni `switch` que decidan cómo se cobra, qué servicio se aplica o qué permite un estado. Las tablas de tarifas y servicios y las clases de estado reemplazan esos `if`.
- **Abierto/cerrado:** tarifas, servicios, avisos, validaciones y tipos de espacio se agregan con clases nuevas (ver la tabla de extensión).
- **Inversión de dependencias:** la fachada depende de abstracciones (`EstrategiaTarifa`, `ValidadorReserva`, `ProcesadorPago`, `ObservadorReserva`), no de las clases concretas.
- **Código duplicado:** los estados heredan de `EstadoReserva` el "no se puede..." por defecto, y cada uno solo escribe las transiciones que permite.
- **Lo que queda repetido a propósito:** `App.java` y `CoworkConfig` arman los mismos objetos, porque así lo pide el método de las guías (primero consola, después Spring).

## 8. Aportes de cada integrante

El trabajo se dividió en cuatro bloques de tamaño equivalente, uno por integrante, y las actividades generales se hicieron entre los cuatro en partes iguales. Cada integrante participó con el **25 %** del proyecto.

| Integrante | Bloque a cargo | Clases y archivos | Documentación | % |
|---|---|---|---|---|
| Santiago Tellez | Patrones creacionales y Strategy: Factory Method, Builder y Strategy | `Espacio`, `Escritorio`, `SalaReuniones`, `Auditorio` y sus fábricas; `Reserva.Builder`, `SolicitudReserva`, `Franja`; `EstrategiaTarifa` y las 3 tarifas | Vista 2 del diagrama de clases | 25 % |
| Alejandro Ruiz | Patrones estructurales: Decorator, Adapter y Facade | `Cotizacion`, `CotizacionEspacio`, `ServicioAdicional` y los 4 servicios; `ProcesadorPago`, `AdaptadorPasarela`, `Pago` y el paquete `externo`; `CoworkFachada`, `CatalogoEspacios`, `RegistroReservas` | Vista 1 del diagrama de clases | 25 % |
| Juan Pablo Gonzales | Patrones de comportamiento: Chain of Responsibility, State y Observer | `ValidadorReserva` y los 5 validadores; `EstadoReserva` y los 4 estados; `ObservadorReserva`, `EventoReserva`, `ResumenReservas`, `AvisoAdministrador`, `CorreoCliente`; excepciones del dominio | Vista 3 del diagrama de clases y diagrama de estados | 25 % |
| Nelson Navarro | Capa Spring Boot y pruebas | `NodocoworkApplication`, `CoworkConfig`, los 3 controladores, los DTO, `ManejadorErrores`, `application.properties`; `consola/App.java`; `pruebas.http`, cuerpos JSON y `resultados.md` | Diagrama de componentes y evidencia de pruebas | 25 % |

Actividades compartidas, en partes iguales:

| Actividad | Santiago Tellez | Alejandro Ruiz | Juan Pablo Gonzales | Nelson Navarro |
|---|---|---|---|---|
| Análisis del caso y diseño general del dominio | 25 % | 25 % | 25 % | 25 % |
| Revisión de antipatrones y principios SOLID | 25 % | 25 % | 25 % | 25 % |
| README del repositorio y documento PDF | 25 % | 25 % | 25 % | 25 % |
| Reflexión del proyecto | 25 % | 25 % | 25 % | 25 % |
| Preparación de la sustentación y del cambio en vivo | 25 % | 25 % | 25 % | 25 % |
| **Participación total en el proyecto** | **25 %** | **25 %** | **25 %** | **25 %** |

## 9. Reflexión

El patrón que más nos sirvió fue **Facade**. Parecía el más simple de todos, pero fue el que hizo fácil el paso de la consola a Spring: como toda la coordinación ya estaba en `CoworkFachada`, cada método de los controladores quedó de una línea y no hubo que reescribir nada del dominio. Muy cerca está la combinación de **Strategy con Decorator** para el precio. Separar "cómo se cobra el espacio" de "qué servicios se agregan" dejó el cálculo sin ningún `if`, y hace que una tarifa o un servicio nuevo sean una clase y una línea en la configuración, que es justo lo que se pide en el cambio en vivo.

El más difícil fue **State**, sobre todo por el pago. Había que decidir en qué momento se cambia el estado: si la reserva pasaba a `FINALIZADA` antes de cobrar y la pasarela rechazaba el pago, tocaba devolverla a `CONFIRMADA`, y eso complicaba todo. Lo dejamos así: `Confirmada` es el único estado que llama a la pasarela, y solo cambia de estado si el cobro sale bien. En los demás estados el cobro ni se intenta. Algo parecido pasó con el número de la reserva y la cadena de validaciones: si el número se asignaba al construir la reserva, las rechazadas gastaban números. Por eso lo asigna el registro, después de validar.

También pensamos en usar Singleton para el consecutivo y el horario, como sugería el banco de problemas. Lo descartamos porque no resolvía nada que no estuviera resuelto: el registro ya es uno solo y el horario viene de `application.properties`. Nos pareció mejor no meter un patrón solo para sumar.

¿Qué haríamos distinto? Escribiríamos pruebas unitarias con JUnit para el dominio desde el principio, en vez de depender del `App.java` y de las pruebas con curl. Definiríamos una interfaz de repositorio para `RegistroReservas`, que permitiría conectar una base de datos sin tocar el dominio. Y aprovecharíamos más el Factory Method: aquí las fábricas solo se usan para cargar los datos de ejemplo, y si la API permitiera crear espacios por tipo, su ventaja se notaría mucho más.
