package servicio;

import modelo.Repartidor;

public record Cotizacion(Repartidor repartidor, long costo, double minutos) {
}
