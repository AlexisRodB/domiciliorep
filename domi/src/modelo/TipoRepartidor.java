package modelo;

import java.util.function.BiFunction;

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
