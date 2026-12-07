package modelo;

/**
 * Repartidor de Domi. Es abstracta porque "un repartidor a secas" no existe:
 * cada tipo concreto (bici, moto, carro, dron...) sabe cotizar a su manera.
 * El servicio solo le pregunta a cada uno; nunca pregunta "¿de qué tipo eres?".
 */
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

    /** Tipo de este repartidor (para listados y reportes). */
    public abstract TipoRepartidor getTipo();

    /** Costo del domicilio, en pesos, para la cantidad de km indicada. */
    public abstract long calcularCosto(double km);

    /** Tiempo estimado, en minutos, para la cantidad de km indicada. */
    public abstract double calcularTiempo(double km);

    /** Indica si puede llevar un pedido según la distancia y si es grande. */
    public abstract boolean puedeLlevar(double km, boolean grande);

    /** Por defecto todos pueden trabajar con lluvia; los vulnerables lo sobrescriben. */
    public boolean soportaLluvia() {
        return true;
    }

    // ---------- Utilidades para las hijas (evitan repetir las fórmulas) ----------

    /** costo = tarifa base + (km × valor por km), redondeado al peso. */
    protected static long costoLineal(long tarifaBase, long valorPorKm, double km) {
        validarKm(km);
        return Math.round(tarifaBase + km * valorPorKm);
    }

    /** minutos = km ÷ velocidad × 60. */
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
