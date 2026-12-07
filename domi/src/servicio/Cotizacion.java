package servicio;

import modelo.Repartidor;

/** Respuesta de un repartidor a la pregunta "¿cuánto y cuánto demoras con este pedido?". */
public record Cotizacion(Repartidor repartidor, long costo, double minutos) {
}
