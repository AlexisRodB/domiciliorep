package modelo;

/**
 * Estados posibles de un pedido y las transiciones permitidas entre ellos.
 * Al ser un enum, es imposible tener un estado inválido.
 */
public enum EstadoPedido {
    EN_CAMINO,
    ENTREGADO,
    CANCELADO;

    /** Un pedido solo puede salir de EN_CAMINO; ENTREGADO y CANCELADO son estados finales. */
    public boolean puedePasarA(EstadoPedido destino) {
        return switch (this) {
            case EN_CAMINO -> destino == ENTREGADO || destino == CANCELADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}
