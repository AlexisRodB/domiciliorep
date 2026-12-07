package modelo;

public enum EstadoPedido {
    EN_CAMINO,
    ENTREGADO,
    CANCELADO;

    public boolean puedePasarA(EstadoPedido destino) {
        return switch (this) {
            case EN_CAMINO -> destino == ENTREGADO || destino == CANCELADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}
