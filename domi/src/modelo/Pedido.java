package modelo;

/**
 * Pedido de Domi. Nace EN_CAMINO y solo puede terminar ENTREGADO o CANCELADO.
 * El número lo asigna el servicio (consecutivo); el pedido solo verifica que sea válido.
 */
public class Pedido {

    private final int numero;
    private final Cliente cliente;
    private final String descripcion;
    private final boolean grande;
    private final double km;
    private final Repartidor repartidor;
    private final long costo;
    private final double tiempoMinutos;
    private EstadoPedido estado = EstadoPedido.EN_CAMINO;

    public Pedido(int numero, Cliente cliente, String descripcion, boolean grande,
                  double km, Repartidor repartidor, long costo, double tiempoMinutos) {
        if (numero < 1) {
            throw new IllegalArgumentException("El número de pedido debe ser mayor que cero.");
        }
        if (cliente == null || repartidor == null) {
            throw new IllegalArgumentException("El pedido necesita un cliente y un repartidor.");
        }
        Validaciones.positivo(km, "kilómetros");
        if (costo < 0 || tiempoMinutos < 0) {
            throw new IllegalArgumentException("El costo y el tiempo no pueden ser negativos.");
        }
        this.numero = numero;
        this.cliente = cliente;
        this.descripcion = Validaciones.textoObligatorio(descripcion, "descripción");
        this.grande = grande;
        this.km = km;
        this.repartidor = repartidor;
        this.costo = costo;
        this.tiempoMinutos = tiempoMinutos;
    }

    public void entregar() {
        cambiarEstado(EstadoPedido.ENTREGADO);
    }

    public void cancelar() {
        cambiarEstado(EstadoPedido.CANCELADO);
    }

    /**
     * Lanza IllegalStateException si el pedido no puede pasar al estado indicado.
     * Permite validar antes de hacer otras operaciones que dependen de la transición.
     */
    public void verificarPuedePasarA(EstadoPedido destino) {
        if (!estado.puedePasarA(destino)) {
            throw new IllegalStateException("El pedido #" + numero + " ya está " + estado
                    + ": solo un pedido EN_CAMINO puede pasar a " + destino + ".");
        }
    }

    private void cambiarEstado(EstadoPedido destino) {
        verificarPuedePasarA(destino);
        this.estado = destino;
    }

    public boolean estaEnCamino() {
        return estado == EstadoPedido.EN_CAMINO;
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isGrande() {
        return grande;
    }

    public double getKm() {
        return km;
    }

    public Repartidor getRepartidor() {
        return repartidor;
    }

    public long getCosto() {
        return costo;
    }

    public double getTiempoMinutos() {
        return tiempoMinutos;
    }

    public EstadoPedido getEstado() {
        return estado;
    }
}
