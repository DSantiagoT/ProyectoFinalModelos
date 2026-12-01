# Resultados de las pruebas de la API

Ejecutadas el 27 de noviembre de 2026 con **Java 17.0.18**, **Spring Boot 4.1.3** y **Tomcat 11.0.27**.

Cómo se hicieron:

1. `mvnw.cmd clean package`: compila sin errores y pasa el test `contextLoads` (1 prueba, 0 fallos).
2. Se arrancó el servidor con `mvnw.cmd spring-boot:run` y se esperó a que dijera `Tomcat started on port 8080`.
3. Con ese servidor recién arrancado se ejecutaron **en orden** las 27 peticiones de `pruebas.http` con `curl -i` (los cuerpos son los de la carpeta `pruebas/`). Después se corrieron 2 pruebas extra.

Resultado: **las 27 pruebas y las 2 extra dieron el código esperado.** Todas las respuestas llegaron con `Content-Type: application/json`.

## Las 27 peticiones de `pruebas.http`

| # | Petición | Esperado | Obtenido | Respuesta (resumida) |
|---|---|---|---|---|
| 1 | `GET /api/espacios` | 200 | 200 | 5 espacios: E-01 y E-02 ($12.000/h), S-01 y S-02 ($50.000/h), A-01 ($200.000/h, mínimo 2 h) |
| 2 | `POST /api/reservas` (reserva-sala.json) | 201 | 201 | id 1, S-01, `"fecha":"2026-12-01"`, 9 a 12, `"Sala Andes 3 h (por hora) + proyector + cafe"`, **precio 205000**, PENDIENTE |
| 3 | `POST /api/reservas` (reserva-escritorio-dia.json) | 201 | 201 | id 2, E-01, 8 a 18, `"por dia"`, asistentes 1, servicios `[]`, notas `""` (valores por defecto), **precio 72000**, PENDIENTE |
| 4 | `POST /api/reservas` (reserva-auditorio-miembro.json) | 201 | 201 | id 3, A-01, tipoCliente `miembro`, `"Auditorio Principal 2 h (membresia) + grabacion + tecnico de apoyo"`, **precio 385000**, PENDIENTE |
| 5 | `POST /api/reservas` (error-cruce.json) | 409 | 409 | `{"error":"El espacio S-01 ya esta reservado el 2026-12-01 de 10:00 a 11:00"}` |
| 6 | `POST /api/reservas` (error-aforo.json) | 400 | 400 | `{"error":"Escritorio Jardin tiene capacidad para 1 persona(s) y la reserva es para 3"}` |
| 7 | `POST /api/reservas` (error-horario.json) | 400 | 400 | `{"error":"Fuera del horario de atencion (de 7:00 a 19:00)"}` |
| 8 | `POST /api/reservas` (error-domingo.json) | 400 | 400 | `{"error":"NodoCowork no abre los domingos"}` |
| 9 | `POST /api/reservas` (error-duracion.json) | 400 | 400 | `{"error":"Un espacio tipo Auditorio se reserva minimo por 2 horas"}` |
| 10 | `POST /api/reservas` (error-membresia.json) | 400 | 400 | `{"error":"La tarifa membresia es solo para clientes con membresia"}` |
| 11 | `POST /api/reservas` (error-servicio.json) | 400 | 400 | `{"error":"Servicio no existe: pizza. Opciones: [proyector, cafe, grabacion, tecnico]"}` |
| 12 | `POST /api/reservas` (error-espacio.json) | 404 | 404 | `{"error":"Espacio no existe: X-99"}` |
| 13 | `POST /api/reservas` (error-json-malo.json) | 400 | 400 | `{"error":"El cuerpo de la peticion no es un JSON valido o tiene un dato con el tipo equivocado"}` |
| 14 | `GET /api/espacios/S-01/disponibilidad?fecha=2026-12-01&desde=10&hasta=11` | 200 | 200 | `{"espacio":"S-01","fecha":"2026-12-01","desde":10,"hasta":11,"disponible":false}` |
| 15 | `GET /api/espacios/S-01/disponibilidad?fecha=2026-12-01&desde=12&hasta=14` | 200 | 200 | `{"espacio":"S-01","fecha":"2026-12-01","desde":12,"hasta":14,"disponible":true}` |
| 16 | `GET /api/espacios/S-01/disponibilidad?fecha=2026-12-01&desde=12` | 400 | 400 | `{"error":"Falta el parametro: hasta"}` |
| 17 | `GET /api/reservas/1` | 200 | 200 | id 1, S-01, precio 205000, PENDIENTE |
| 18 | `GET /api/reservas/99` | 404 | 404 | `{"error":"Reserva no existe: 99"}` |
| 19 | `GET /api/reservas` | 200 | 200 | 3 reservas (ids 1, 2 y 3), todas PENDIENTE |
| 20 | `POST /api/reservas/1/pago` (pago-ok.json) | 409 | 409 | `{"error":"Primero debe confirmar la reserva para poder pagarla"}` |
| 21 | `POST /api/reservas/1/confirmar` | 200 | 200 | id 1, CONFIRMADA |
| 22 | `POST /api/reservas/1/pago` (pago-sin-fondos.json) | 402 | 402 | `{"error":"Pago rechazado por la pasarela: Fondos insuficientes"}`. La reserva sigue CONFIRMADA: en el log no hay cambio de estado |
| 23 | `POST /api/reservas/1/pago` (pago-ok.json) | 200 | 200 | id 1, FINALIZADA, `"referenciaPago":"TX-5001"` |
| 24 | `POST /api/reservas/1/confirmar` | 409 | 409 | `{"error":"No se puede confirmar una reserva en estado FINALIZADA"}` |
| 25 | `POST /api/reservas/2/cancelar` | 200 | 200 | id 2, CANCELADA |
| 26 | `POST /api/reservas/2/pago` (pago-ok.json) | 409 | 409 | `{"error":"No se puede pagar una reserva en estado CANCELADA"}` |
| 27 | `GET /api/resumen` | 200 | 200 | `{"creadas":3,"confirmadas":1,"canceladas":1,"pagadas":1,"ingresos":205000}` |

## Pruebas extra (no están en `pruebas.http`)

Se corrieron después de la 27, con el mismo servidor.

| # | Petición | Esperado | Obtenido | Respuesta |
|---|---|---|---|---|
| E1 | `GET /api/reservas/abc` | 400 | 400 | `{"error":"Valor invalido para id: abc"}` |
| E2 | `GET /api/espacios/S-01/disponibilidad?fecha=hola&desde=9&hasta=10` | 400 | 400 | `{"error":"Valor invalido para fecha: hola"}` |

## Revisiones

- **Fechas:** todas salen como texto `"2026-12-01"`, nunca como un arreglo de números.
- **Errores:** los 15 errores de las 27 peticiones y los 2 de las pruebas extra llegan como `{"error": "..."}`. Eso incluye el JSON mal escrito (paso 13) y el parámetro que falta (paso 16).
- **Precios:** 205000 (sala), 72000 (escritorio por día) y 385000 (auditorio con membresía).
- **Resumen final:** creadas 3, confirmadas 1, canceladas 1, pagadas 1 e ingresos 205000.
- **Dominio sin Spring:** buscar `springframework` en `src/main/java/edu/modelos/nodocowork/dominio` no da ningún resultado.

## Log del servidor

Las líneas donde se ven los patrones, en el orden en que salieron. Las 5 de `[Fabrica]` aparecen al arrancar, cuando `CoworkConfig` crea los espacios. Las demás salen con las peticiones.

```
[Fabrica] Espacio creado: E-01 Escritorio Ventana (Escritorio)
[Fabrica] Espacio creado: E-02 Escritorio Jardin (Escritorio)
[Fabrica] Espacio creado: S-01 Sala Andes (Sala de reuniones)
[Fabrica] Espacio creado: S-02 Sala Caribe (Sala de reuniones)
[Fabrica] Espacio creado: A-01 Auditorio Principal (Auditorio)
2026-11-27T22:47:24.232-05:00  INFO 8612 --- [nodocowork] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
[Admin] Reserva #1 CREADA | Sala Andes | 2026-12-01 de 9:00 a 12:00 | $205000
[Correo] Para Ana Torres: su reserva #1 en Sala Andes fue creada
[Admin] Reserva #2 CREADA | Escritorio Ventana | 2026-12-01 de 8:00 a 18:00 | $72000
[Correo] Para Luis Perez: su reserva #2 en Escritorio Ventana fue creada
[Admin] Reserva #3 CREADA | Auditorio Principal | 2026-12-01 de 14:00 a 16:00 | $385000
[Correo] Para Empresa Andina: su reserva #3 en Auditorio Principal fue creada
  [Estado] Reserva #1: PENDIENTE -> CONFIRMADA
[Admin] Reserva #1 CONFIRMADA | Sala Andes | 2026-12-01 de 9:00 a 12:00 | $205000
[Correo] Para Ana Torres: su reserva #1 en Sala Andes fue confirmada
[Pasarela externa] NODO-00001: cobro de 20500000 centavos COP
[Pasarela externa] NODO-00001: cobro de 20500000 centavos COP
  [Estado] Reserva #1: CONFIRMADA -> FINALIZADA
[Admin] Reserva #1 PAGADA | Sala Andes | 2026-12-01 de 9:00 a 12:00 | $205000
[Correo] Para Ana Torres: su reserva #1 en Sala Andes fue pagada
  [Estado] Reserva #2: PENDIENTE -> CANCELADA
[Admin] Reserva #2 CANCELADA | Escritorio Ventana | 2026-12-01 de 8:00 a 18:00 | $72000
[Correo] Para Luis Perez: su reserva #2 en Escritorio Ventana fue cancelada
```

Qué patrón muestra cada etiqueta:

- `[Fabrica]`: **Factory Method**. Cada fábrica crea su tipo de espacio.
- `[Estado]`: **State**. Solo aparecen las transiciones permitidas. Los intentos rechazados (pasos 20, 24 y 26) no dejan línea.
- `[Pasarela externa]`: **Adapter**. La pasarela recibe la referencia `NODO-00001` y el valor en centavos (205000 × 100). El primer cobro es el del paso 22: se rechaza y no hay cambio de estado. El segundo es el del paso 23: se aprueba y la reserva pasa a FINALIZADA.
- `[Admin]` y `[Correo]`: **Observer**. La fachada avisa a todos los suscritos en cada evento. El tercer observador, `ResumenReservas`, no imprime nada: es el que alimenta `GET /api/resumen`.

Las reservas rechazadas (pasos 5 a 13) no generan ningún aviso y no se guardan: el listado del paso 19 solo trae las reservas 1, 2 y 3.
