package servicio;

import java.util.List;
import java.util.Optional;

public interface EstrategiaAsignacion {

    Optional<Cotizacion> elegir(List<Cotizacion> candidatas);
}
