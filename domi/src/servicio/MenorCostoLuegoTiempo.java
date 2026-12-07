package servicio;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MenorCostoLuegoTiempo implements EstrategiaAsignacion {

    private static final Comparator<Cotizacion> CRITERIO =
            Comparator.comparingLong(Cotizacion::costo)
                    .thenComparingDouble(Cotizacion::minutos);

    @Override
    public Optional<Cotizacion> elegir(List<Cotizacion> candidatas) {
        return candidatas.stream().min(CRITERIO);
    }
}
