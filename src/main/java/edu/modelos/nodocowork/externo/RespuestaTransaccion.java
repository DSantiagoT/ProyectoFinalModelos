package edu.modelos.nodocowork.externo;

// RespuestaTransaccion.java
// Parte de la libreria EXTERNA (simulada). Asi responde la pasarela:
// codigo "00" = aprobada; cualquier otro codigo = rechazada (y el motivo va en "mensaje").
public record RespuestaTransaccion(String codigo, String idTransaccion, String mensaje) { }
