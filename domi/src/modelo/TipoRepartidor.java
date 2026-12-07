package modelo;

import java.util.function.BiFunction;

/**
 * Catálogo de tipos de repartidor y su "fábrica".
 * Es el único lugar donde se registra un tipo nuevo: el menú, el servicio y los reportes
 * se alimentan de {@link #values()} y no necesitan cambios cuando aparece un tipo nuevo.
 */
public enum TipoRepartidor {
    BICI("Bici", Bici::new),
    MOTO("Moto", Moto::new),
    CARRO("Carro", Carro::new),
    DRON("Dron", Dron::new);

    private final String etiqueta;
    private final BiFunction<String, String, Repartidor> fabrica;

    TipoRepartidor(String etiqueta, BiFunction<String, String, Repartidor> fabrica) {
        this.etiqueta = etiqueta;
        this.fabrica = fabrica;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public Repartidor crear(String codigo, String nombre) {
        return fabrica.apply(codigo, nombre);
    }

    /** Convierte lo que escribió el operador ("moto", "Dron"...) en un tipo. */
    public static TipoRepartidor desdeTexto(String texto) {
        if (texto != null) {
            for (TipoRepartidor tipo : values()) {
                if (tipo.etiqueta.equalsIgnoreCase(texto.strip())) {
                    return tipo;
                }
            }
        }
        throw new IllegalArgumentException("Tipo de repartidor no válido: «" + texto + "».");
    }
}
