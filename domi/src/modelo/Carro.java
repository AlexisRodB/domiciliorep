package modelo;

/** Repartidor en carro: el más caro, pero sin límite de distancia y el único que lleva pedidos grandes. */
public class Carro extends Repartidor {

    private static final long TARIFA_BASE = 5_000;
    private static final long VALOR_POR_KM = 1_200;
    private static final double VELOCIDAD_KM_H = 25;

    public Carro(String codigo, String nombre) {
        super(codigo, nombre);
    }

    @Override
    public TipoRepartidor getTipo() {
        return TipoRepartidor.CARRO;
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
        return true; // sin límite de distancia y lleva pedidos de cualquier tamaño
    }
}
