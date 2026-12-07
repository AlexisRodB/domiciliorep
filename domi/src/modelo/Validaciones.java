package modelo;

final class Validaciones {

    private Validaciones() {
    }

    static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo «" + campo + "» no puede estar vacío.");
        }
        return valor.strip();
    }

    static void positivo(double valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo «" + campo + "» debe ser mayor que cero.");
        }
    }
}
