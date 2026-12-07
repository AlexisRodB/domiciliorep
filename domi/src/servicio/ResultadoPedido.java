package servicio;

import java.util.List;
import modelo.Pedido;

public record ResultadoPedido(Pedido pedido, List<Cotizacion> cotizaciones) {

    public ResultadoPedido {
        cotizaciones = List.copyOf(cotizaciones);
    }
}
