package modelo;

/** Repartidor en moto: punto medio entre costo y velocidad; no lleva pedidos grandes. */
public class Moto extends Repartidor {

    private static final long TARIFA_BASE = 3_000;
    private static final long VALOR_POR_KM = 1_000;
    private static final double VELOCIDAD_KM_H = 30;
    private static final double DISTANCIA_MAXIMA_KM = 15;

    public Moto(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public TipoRepartidor getTipo() {
        return TipoRepartidor.MOTO;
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
}
