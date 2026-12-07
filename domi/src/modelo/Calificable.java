package modelo;

/**
 * Contrato de todo lo que puede recibir calificaciones de los clientes.
 */
public interface Calificable {

    int CALIFICACION_MINIMA = 1;
    int CALIFICACION_MAXIMA = 5;

    /**
     * Registra una calificación.
     *
     * @throws IllegalArgumentException si la puntuación está fuera del rango permitido
     */
    void calificar(int puntuacion);

    /** Promedio de las calificaciones recibidas; 0 si aún no tiene ninguna. */
    double obtenerPromedio();
}
