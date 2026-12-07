package servicio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.Cliente;
import modelo.EstadoPedido;
import modelo.Pedido;
import modelo.Repartidor;
import modelo.TipoRepartidor;

/**
 * Reglas de negocio de Domi. No lee del teclado ni imprime nada: recibe datos, decide y devuelve resultados.
 * Cada tipo de repartidor sabe cotizar; este servicio solo les pregunta y nunca pregunta "¿de qué tipo eres?".
 */
public final class DomiService {

    /** Recargo del modo lluvia, en porcentaje. */
    private static final long RECARGO_LLUVIA_PORCENTAJE = 20;

    private final Map<String, Cliente> clientes = new LinkedHashMap<>(); // cédula → cliente
    private final List<Repartidor> repartidores = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final CoberturaBarrios cobertura = new CoberturaBarrios();
    private final EstrategiaAsignacion estrategiaAsignacion;

    private boolean modoLluvia;
    private int siguienteNumeroPedido = 1;

    public DomiService() {
        this(new MenorCostoLuegoTiempo());
    }

    public DomiService(EstrategiaAsignacion estrategiaAsignacion) {
        this.estrategiaAsignacion = estrategiaAsignacion;
        cargarDatosDeArranque();
    }

    // ===================== Clientes =====================

    public Cliente registrarCliente(String cedula, String nombre, String telefono,
                                    String barrio, String direccion) {
        String barrioOficial = cobertura.resolver(barrio);
        Cliente cliente = new Cliente(cedula, nombre, telefono, barrioOficial, direccion);
        if (clientes.containsKey(cliente.getCedula())) {
            throw new IllegalArgumentException("Ya existe un cliente con la cédula " + cliente.getCedula() + ".");
        }
        clientes.put(cliente.getCedula(), cliente);
        return cliente;
    }

    public List<Cliente> listarClientes() {
        return List.copyOf(clientes.values());
    }

    public Cliente buscarCliente(String cedula) {
        Cliente cliente = clientes.get(cedula == null ? "" : cedula.strip());
        if (cliente == null) {
            throw new IllegalArgumentException("No existe un cliente con la cédula «" + cedula + "».");
        }
        return cliente;
    }

    /** Un valor nulo significa "dejar como está". La cédula no se puede editar: es la identidad del cliente. */
    public Cliente editarCliente(String cedula, String telefono, String barrio, String direccion) {
        Cliente cliente = buscarCliente(cedula);
        String nuevoTelefono = telefono != null ? telefono : cliente.getTelefono();
        String nuevoBarrio = barrio != null ? cobertura.resolver(barrio) : cliente.getBarrio();
        String nuevaDireccion = direccion != null ? direccion : cliente.getDireccion();
        cliente.actualizarContacto(nuevoTelefono, nuevoBarrio, nuevaDireccion);
        return cliente;
    }

    public void eliminarCliente(String cedula) {
        Cliente cliente = buscarCliente(cedula);
        pedidos.stream()
                .filter(p -> p.estaEnCamino() && p.getCliente() == cliente)
                .findFirst()
                .ifPresent(p -> {
                    throw new IllegalStateException("No se puede eliminar a " + cliente.getNombre()
                            + ": tiene el pedido #" + p.getNumero() + " EN_CAMINO.");
                });
        clientes.remove(cliente.getCedula());
    }

    // ===================== Repartidores =====================

    public Repartidor registrarRepartidor(String codigo, String nombre, TipoRepartidor tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Debe indicar el tipo de repartidor.");
        }
        Repartidor repartidor = tipo.crear(codigo, nombre);
        if (buscarRepartidorOpcional(repartidor.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un repartidor con el código " + repartidor.getCodigo() + ".");
        }
        repartidores.add(repartidor);
        return repartidor;
    }

    public List<Repartidor> listarRepartidores() {
        return List.copyOf(repartidores);
    }

    public Repartidor cambiarDisponibilidad(String codigo) {
        Repartidor repartidor = buscarRepartidor(codigo);
        if (tienePedidoEnCamino(repartidor)) {
            throw new IllegalStateException(repartidor.getNombre()
                    + " está en un domicilio; su disponibilidad se libera al entregar o cancelar el pedido.");
        }
        repartidor.setDisponible(!repartidor.isDisponible());
        return repartidor;
    }

    public Repartidor buscarRepartidor(String codigo) {
        Repartidor repartidor = buscarRepartidorOpcional(codigo);
        if (repartidor == null) {
            throw new IllegalArgumentException("No existe un repartidor con el código «" + codigo + "».");
        }
        return repartidor;
    }

    // ===================== Pedidos =====================

    /**
     * Cotiza con todos los repartidores que pueden llevar el pedido, elige al mejor según la estrategia
     * de asignación, crea el pedido EN_CAMINO y deja al repartidor no disponible.
     *
     * @throws IllegalStateException si ningún repartidor puede llevarlo (el pedido no se crea)
     */
    public ResultadoPedido crearPedido(String cedula, String descripcion, boolean grande) {
        Cliente cliente = buscarCliente(cedula);
        double km = cobertura.distanciaKm(cliente.getBarrio());

        List<Cotizacion> cotizaciones = cotizar(km, grande);
        Cotizacion ganadora = estrategiaAsignacion.elegir(cotizaciones)
                .orElseThrow(() -> new IllegalStateException(
                        "Ningún repartidor disponible puede llevar este pedido"
                                + (modoLluvia ? " (modo lluvia activo)." : ".")
                                + " El pedido no fue creado."));

        Repartidor repartidor = ganadora.repartidor();
        Pedido pedido = new Pedido(siguienteNumeroPedido, cliente, descripcion, grande,
                km, repartidor, ganadora.costo(), ganadora.minutos());

        // Todo lo que podía fallar ya pasó: ahora sí se modifica el estado del sistema.
        siguienteNumeroPedido++;
        repartidor.setDisponible(false);
        pedidos.add(pedido);
        return new ResultadoPedido(pedido, cotizaciones);
    }

    /** Verifica que el pedido exista y esté EN_CAMINO, antes de pedir la calificación al cliente. */
    public void verificarPuedeEntregarse(int numero) {
        buscarPedido(numero).verificarPuedePasarA(EstadoPedido.ENTREGADO);
    }

    /** Entrega el pedido, registra la calificación del cliente y libera al repartidor. */
    public Pedido entregarPedido(int numero, int calificacion) {
        Pedido pedido = buscarPedido(numero);
        pedido.verificarPuedePasarA(EstadoPedido.ENTREGADO);
        Repartidor repartidor = pedido.getRepartidor();
        repartidor.calificar(calificacion); // si la calificación es inválida lanza antes de cambiar nada
        pedido.entregar();
        repartidor.setDisponible(true);
        return pedido;
    }

    public Pedido cancelarPedido(int numero) {
        Pedido pedido = buscarPedido(numero);
        pedido.cancelar();
        pedido.getRepartidor().setDisponible(true);
        return pedido;
    }

    public Pedido buscarPedido(int numero) {
        return pedidos.stream()
                .filter(p -> p.getNumero() == numero)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No existe el pedido #" + numero + "."));
    }

    public List<Pedido> listarPedidos() {
        return List.copyOf(pedidos);
    }

    // ===================== Modo lluvia =====================

    /** Activa o desactiva el modo lluvia y devuelve el nuevo estado. */
    public boolean alternarModoLluvia() {
        modoLluvia = !modoLluvia;
        return modoLluvia;
    }

    public boolean isModoLluvia() {
        return modoLluvia;
    }

    // ===================== Cierre del día =====================

    public ReporteCierre generarCierreDelDia() {
        Map<EstadoPedido, Integer> pedidosPorEstado = new EnumMap<>(EstadoPedido.class);
        for (EstadoPedido estado : EstadoPedido.values()) {
            pedidosPorEstado.put(estado, 0);
        }
        Map<TipoRepartidor, Long> ingresosPorTipo = new EnumMap<>(TipoRepartidor.class);
        for (TipoRepartidor tipo : TipoRepartidor.values()) {
            ingresosPorTipo.put(tipo, 0L);
        }

        long ingresosTotales = 0;
        for (Pedido pedido : pedidos) {
            pedidosPorEstado.merge(pedido.getEstado(), 1, Integer::sum);
            if (pedido.getEstado() == EstadoPedido.ENTREGADO) {
                ingresosTotales += pedido.getCosto();
                ingresosPorTipo.merge(pedido.getRepartidor().getTipo(), pedido.getCosto(), Long::sum);
            }
        }

        var estrella = repartidores.stream()
                .filter(r -> r.getCantidadCalificaciones() > 0)
                .max(Comparator.comparingDouble(Repartidor::obtenerPromedio));

        return new ReporteCierre(pedidos.size(), pedidosPorEstado, ingresosTotales, ingresosPorTipo, estrella);
    }

    // ===================== Apoyo =====================

    /** Barrios con cobertura, para mostrarlos al operador. */
    public List<String> listarBarrios() {
        return List.copyOf(cobertura.listar());
    }

    /**
     * Le pregunta a cada repartidor disponible si puede llevar el pedido y, de ser así, cuánto cobra
     * y cuánto demora. Aquí NO hay ningún "si es bici... si es moto...": eso es polimorfismo.
     */
    private List<Cotizacion> cotizar(double km, boolean grande) {
        List<Cotizacion> cotizaciones = new ArrayList<>();
        for (Repartidor repartidor : repartidores) {
            if (puedeTrabajarAhora(repartidor) && repartidor.puedeLlevar(km, grande)) {
                long costo = aplicarRecargoDeLluvia(repartidor.calcularCosto(km));
                cotizaciones.add(new Cotizacion(repartidor, costo, repartidor.calcularTiempo(km)));
            }
        }
        return cotizaciones;
    }

    private boolean puedeTrabajarAhora(Repartidor repartidor) {
        return repartidor.isDisponible() && (!modoLluvia || repartidor.soportaLluvia());
    }

    /** Aritmética entera para evitar errores de redondeo con decimales (4.500 + 20 % = 5.400). */
    private long aplicarRecargoDeLluvia(long costo) {
        if (!modoLluvia) {
            return costo;
        }
        return (costo * (100 + RECARGO_LLUVIA_PORCENTAJE) + 50) / 100;
    }

    private boolean tienePedidoEnCamino(Repartidor repartidor) {
        return pedidos.stream().anyMatch(p -> p.estaEnCamino() && p.getRepartidor() == repartidor);
    }

    private Repartidor buscarRepartidorOpcional(String codigo) {
        if (codigo == null) {
            return null;
        }
        String buscado = codigo.strip();
        return repartidores.stream()
                .filter(r -> r.getCodigo().equalsIgnoreCase(buscado))
                .findFirst()
                .orElse(null);
    }

    private void cargarDatosDeArranque() {
        cobertura.agregar("Chapinero", 1.5);
        cobertura.agregar("Teusaquillo", 3.0);
        cobertura.agregar("La Candelaria", 4.5);
        cobertura.agregar("Usaquén", 6.0);
        cobertura.agregar("Cedritos", 8.0);
        cobertura.agregar("Fontibón", 11.0);
        cobertura.agregar("Suba", 12.0);
        cobertura.agregar("Kennedy", 14.0);
        cobertura.agregar("Bosa", 18.0);

        registrarRepartidor("R-01", "Camila Torres", TipoRepartidor.BICI);
        registrarRepartidor("R-02", "Andrés Mejía", TipoRepartidor.MOTO);
        registrarRepartidor("R-03", "Jorge Pardo", TipoRepartidor.CARRO);

        registrarCliente("1020304050", "Laura Gómez", "3001234567", "Teusaquillo", "Calle 45 # 15-20");
        registrarCliente("1030405060", "Mateo Rincón", "3109876543", "Usaquén", "Carrera 7 # 120-15");
    }
}
