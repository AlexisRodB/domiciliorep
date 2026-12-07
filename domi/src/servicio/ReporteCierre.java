package servicio;

import java.util.Map;
import java.util.Optional;
import modelo.EstadoPedido;
import modelo.Repartidor;
import modelo.TipoRepartidor;

public record ReporteCierre(
        int totalPedidos,
        Map<EstadoPedido, Integer> pedidosPorEstado,
        long ingresosTotales,
        Map<TipoRepartidor, Long> ingresosPorTipo,
        Optional<Repartidor> repartidorEstrella) {

    public ReporteCierre {
        pedidosPorEstado = Map.copyOf(pedidosPorEstado);
        ingresosPorTipo = Map.copyOf(ingresosPorTipo);
    }
}
