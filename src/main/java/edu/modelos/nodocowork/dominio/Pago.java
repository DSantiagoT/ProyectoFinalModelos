package edu.modelos.nodocowork.dominio;

// Pago.java
// Resultado de un cobro aprobado, en NUESTRO formato: la referencia que dio la pasarela
// y el valor cobrado en pesos.
public record Pago(String referencia, int monto) { }
