package modelo;

/** Repartidor en bicicleta: barata, lenta, corta distancia, sin pedidos grandes y sin lluvia. */
public class Bici extends Repartidor {

    private static final long TARIFA_BASE = 2_000;
    private static final long VALOR_POR_KM = 800;
    private static final double VELOCIDAD_KM_H = 15;
    private static final double DISTANCIA_MAXIMA_KM = 5;

    public Bici(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public TipoRepartidor getTipo() {
        return TipoRepartidor.BICI;
    }

    @Override
    public long calcularCosto(double km) {
        return costoLineal(TARIFA_BASE, VALOR_POR_KM, km);
    }

    @Override
    public double calcularTiempo(double km) {
        return minutosPara(km, VELOCIDAD_KM_H);
    }

    @Override
    public boolean puedeLlevar(double km, boolean grande) {
        return !grande && km <= DISTANCIA_MAXIMA_KM;
    }

    @Override
    public boolean soportaLluvia() {
        return false;
    }
}
