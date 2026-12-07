package modelo;

public interface Calificable {

    int CALIFICACION_MINIMA = 1;
    int CALIFICACION_MAXIMA = 5;

    void calificar(int puntuacion);

    double obtenerPromedio();
}
