package servicio;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Zona de cobertura de Domi: qué barrios se atienden y a cuántos km del local están.
 * El operador nunca escribe kilómetros: salen de aquí.
 */
public class CoberturaBarrios {

    private final Set<String> barrios = new HashSet<>();
    private final Map<String, Double> distanciasKm = new HashMap<>();

    public void agregar(String barrio, double km) {
        if (barrio == null || barrio.isBlank() || km <= 0) {
            throw new IllegalArgumentException("Un barrio necesita nombre y una distancia mayor que cero.");
        }
        String nombre = barrio.strip();
        barrios.add(nombre);
        distanciasKm.put(nombre, km);
    }

    /**
     * Devuelve el nombre oficial del barrio sin importar mayúsculas ni tildes
     * ("usaquen" → "Usaquén").
     *
     * @throws IllegalArgumentException si el barrio no tiene cobertura
     */
    public String resolver(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El campo «barrio» no puede estar vacío.");
        }
        String buscado = normalizar(texto);
        for (String barrio : barrios) {
            if (normalizar(barrio).equals(buscado)) {
                return barrio;
            }
        }
        throw new IllegalArgumentException("Sin cobertura: Domi no entrega en «" + texto.strip() + "».");
    }

    /** Distancia en km desde el local de Chapinero. Recibe el nombre oficial del barrio. */
    public double distanciaKm(String barrio) {
        Double km = distanciasKm.get(barrio);
        if (km == null) {
            throw new IllegalArgumentException("Sin cobertura: Domi no entrega en «" + barrio + "».");
        }
        return km;
    }

    /** Barrios con cobertura, en orden alfabético. */
    public Set<String> listar() {
        return new TreeSet<>(barrios);
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
