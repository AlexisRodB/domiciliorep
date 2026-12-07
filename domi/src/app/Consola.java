package app;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Entrada y salida de la terminal. Todo se lee como texto con nextLine() (evita la trampa del buffer
 * del Scanner) y se convierte a número solo cuando hace falta.
 */
class Consola {

    private final Scanner scanner;
    private final PrintStream salida;

    Consola(Scanner scanner, PrintStream salida) {
        this.scanner = scanner;
        this.salida = salida;
    }

    String leerTexto(String mensaje) {
        salida.print(mensaje);
        return scanner.nextLine();
    }

    /** Lee un texto; si el operador solo presiona Enter devuelve null (útil para "dejar como está"). */
    String leerTextoOpcional(String mensaje) {
        String texto = leerTexto(mensaje);
        return texto.isBlank() ? null : texto;
    }

    /** @throws IllegalArgumentException con un mensaje claro si lo escrito no es un número entero */
    int leerEntero(String mensaje) {
        String texto = leerTexto(mensaje).strip();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("«" + texto + "» no es un número válido.");
        }
    }

    /** Pregunta de sí o no; repite hasta que el operador responda s o n. */
    boolean leerSiNo(String mensaje) {
        while (true) {
            String respuesta = leerTexto(mensaje).strip().toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("si") || respuesta.equals("sí")) {
                return true;
            }
            if (respuesta.equals("n") || respuesta.equals("no")) {
                return false;
            }
            mostrarError("Responda con 's' o 'n'.");
        }
    }

    void mostrar(String texto) {
        salida.println(texto);
    }

    void mostrarExito(String texto) {
        salida.println("✔ " + texto);
    }

    void mostrarError(String texto) {
        salida.println("✖ " + texto);
    }
}
