package modelo;

/** Dron de reparto: rápido y económico, pero de corto alcance, sin pedidos grandes y sin lluvia. */
public class Dron extends Repartidor {

    private static final long TARIFA_BASE = 4_000;
    private static final long VALOR_POR_KM = 600;
    private static final double VELOCIDAD_KM_H = 50;
    private static final double DISTANCIA_MAXIMA_KM = 8;

    public Dron(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public TipoRepartidor getTipo() {
        return TipoRepartidor.DRON;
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
