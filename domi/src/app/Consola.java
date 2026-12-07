package app;

import java.io.PrintStream;
import java.util.Scanner;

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

    String leerTextoOpcional(String mensaje) {
        String texto = leerTexto(mensaje);
        return texto.isBlank() ? null : texto;
    }

    int leerEntero(String mensaje) {
        String texto = leerTexto(mensaje).strip();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("«" + texto + "» no es un número válido.");
        }
    }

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
