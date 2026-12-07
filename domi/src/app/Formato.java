package app;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Formato de valores para mostrar en terminal al estilo colombiano: $4.400 · 7,2 min · 3,0 km. */
final class Formato {

    private Formato() {
    }

    static String moneda(long pesos) {
        return "$" + new DecimalFormat("#,##0", simbolos()).format(pesos);
    }

    static String minutos(double minutos) {
        double redondeado = Math.round(minutos * 10) / 10.0;
        return new DecimalFormat("0.#", simbolos()).format(redondeado) + " min";
    }

    static String km(double km) {
        return new DecimalFormat("0.0", simbolos()).format(km) + " km";
    }

    static String promedio(double promedio, int cantidad) {
        if (cantidad == 0) {
            return "sin calificaciones";
        }
        return new DecimalFormat("0.0", simbolos()).format(promedio) + " ★ (" + cantidad + ")";
    }

    private static DecimalFormatSymbols simbolos() {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return simbolos;
    }
}
