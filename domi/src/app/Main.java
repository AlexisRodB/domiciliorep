package app;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import servicio.DomiService;

/** Punto de entrada: arma las piezas y arranca el menú. Aquí no vive ninguna regla de negocio. */
public class Main {

    public static void main(String[] args) {
        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        DomiService servicio = new DomiService();
        Consola consola = new Consola(scanner, salida);
        new MenuOperador(servicio, consola).ejecutar();
    }
}
