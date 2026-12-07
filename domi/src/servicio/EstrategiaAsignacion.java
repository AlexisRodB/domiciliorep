package servicio;

import java.util.List;
import java.util.Optional;

/**
 * Regla para elegir al ganador entre varias cotizaciones.
 * Es una interfaz para poder cambiar la regla sin tocar DomiService (principio abierto/cerrado).
 */
public interface EstrategiaAsignacion {

    /** Devuelve la mejor cotización, o vacío si no hay candidatas. */
    Optional<Cotizacion> elegir(List<Cotizacion> candidatas);
}
