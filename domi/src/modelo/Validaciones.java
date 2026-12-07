package modelo;

/**
 * Validaciones reutilizables por las clases del modelo.
 * Evita repetir las mismas comprobaciones en cada setter.
 */
final class Validaciones {

    private Validaciones() {
    }

    /** Verifica que el texto no sea nulo ni vacío y devuelve la versión sin espacios sobrantes. */
    static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo «" + campo + "» no puede estar vacío.");
        }
        return valor.strip();
    }

    /** Verifica que un número sea positivo (mayor que cero). */
    static void positivo(double valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo «" + campo + "» debe ser mayor que cero.");
        }
    }
}
