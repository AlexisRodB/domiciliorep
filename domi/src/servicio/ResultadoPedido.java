package servicio;

import java.util.List;
import modelo.Pedido;

/** Lo que devuelve el servicio al crear un pedido: el pedido y todas las cotizaciones consideradas. */
public record ResultadoPedido(Pedido pedido, List<Cotizacion> cotizaciones) {

    public ResultadoPedido {
        cotizaciones = List.copyOf(cotizaciones);
    }
}
