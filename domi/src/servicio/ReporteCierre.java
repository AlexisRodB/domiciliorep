package servicio;

import java.util.Map;
import java.util.Optional;
import modelo.EstadoPedido;
import modelo.Repartidor;
import modelo.TipoRepartidor;

/** Datos del cierre del día. El servicio los calcula; la terminal solo los muestra. */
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
