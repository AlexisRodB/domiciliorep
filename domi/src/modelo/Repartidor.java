package modelo;


public abstract class Repartidor implements Calificable {

    private final String codigo;
    private String nombre;
    private boolean disponible = true;
    private int sumaCalificaciones;
    private int cantidadCalificaciones;

    protected Repartidor(String codigo, String nombre) {
        this.codigo = Validaciones.textoObligatorio(codigo, "código").toUpperCase();
        this.nombre = Validaciones.textoObligatorio(nombre, "nombre");
    }

    // ---------- Comportamiento propio de cada tipo ----------

    public abstract TipoRepartidor getTipo();

    public abstract long calcularCosto(double km);

    public abstract double calcularTiempo(double km);

    public abstract boolean puedeLlevar(double km, boolean grande);

    public boolean soportaLluvia() {
        return true;
    }

    // ---------- Utilidades para las hijas (evitan repetir las fórmulas) ----------

    protected static long costoLineal(long tarifaBase, long valorPorKm, double km) {
        validarKm(km);
        return Math.round(tarifaBase + km * valorPorKm);
    }

    protected static double minutosPara(double km, double velocidadKmPorHora) {
        validarKm(km);
        return km / velocidadKmPorHora * 60;
    }

    private static void validarKm(double km) {
        if (km < 0) {
            throw new IllegalArgumentException("Los kilómetros no pueden ser negativos.");
        }
    }

    // ---------- Calificable ----------

    @Override
    public void calificar(int puntuacion) {
        if (puntuacion < CALIFICACION_MINIMA || puntuacion > CALIFICACION_MAXIMA) {
            throw new IllegalArgumentException("La calificación debe estar entre "
                    + CALIFICACION_MINIMA + " y " + CALIFICACION_MAXIMA + ".");
        }
        sumaCalificaciones += puntuacion;
        cantidadCalificaciones++;
    }

    @Override
    public double obtenerPromedio() {
        return cantidadCalificaciones == 0 ? 0 : (double) sumaCalificaciones / cantidadCalificaciones;
    }

    public int getCantidadCalificaciones() {
        return cantidadCalificaciones;
    }

    // ---------- Datos básicos ----------

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validaciones.textoObligatorio(nombre, "nombre");
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        return codigo + " " + nombre + " (" + getTipo().getEtiqueta() + ")";
    }
}
