package pruebas;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import modelo.EstadoPedido;
import modelo.Pedido;
import modelo.Repartidor;
import modelo.TipoRepartidor;
import servicio.DomiService;
import servicio.ReporteCierre;

/**
 * Casos de prueba de aceptación de la sección 11 (más algunos extra), sin frameworks:
 * es un programa normal que se ejecuta con "Run". Termina con código 1 si algo falla.
 * Cada caso parte de los datos de arranque, con todos los repartidores disponibles.
 */
public class PruebasAceptacion {

    private static final String LAURA = "1020304050"; // Teusaquillo (3 km)
    private static final String MATEO = "1030405060"; // Usaquén (6 km)

    private static int exitosos;
    private static int fallidos;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("=== Casos de prueba de aceptación · Domi ===\n");

        caso1TelefonoConLetras();
        caso2BarrioSinCobertura();
        caso3PedidoAChapinero();
        caso4PedidoATeusaquillo();
        caso5PedidoAUsaquen();
        caso6PedidoGrandeATeusaquillo();
        caso7PedidoABosa();
        caso8BiciNoDisponible();
        caso9CancelarPedidoEntregado();
        caso10Lluvia();
        caso11Dron();
        caso12DronYLluvia();

        System.out.println("\n--- Pruebas adicionales ---");
        extraCalificacionInvalida();
        extraNoEliminarClienteConPedidoEnCamino();
        extraPedidoNoSeCreaSinRepartidores();
        extraCierreDelDia();

        System.out.printf("%nResultado: %d correctas, %d fallidas.%n", exitosos, fallidos);
        if (fallidos > 0) {
            System.exit(1);
        }
    }

    // ---------- Nivel Base ----------

    private static void caso1TelefonoConLetras() {
        DomiService s = new DomiService();
        boolean rechazado = lanza(IllegalArgumentException.class,
                () -> s.registrarCliente("999", "Pedro", "300ABC1234", "Chapinero", "Calle 1"));
        verificar("1. Teléfono 300ABC1234 → error y no se registra",
                rechazado && s.listarClientes().size() == 2);
    }

    private static void caso2BarrioSinCobertura() {
        DomiService s = new DomiService();
        boolean rechazado = lanza(IllegalArgumentException.class,
                () -> s.registrarCliente("999", "Pedro", "3001234567", "Soacha", "Calle 1"));
        verificar("2. Barrio Soacha → error: sin cobertura", rechazado && s.listarClientes().size() == 2);
    }

    // ---------- Nivel Corazón ----------

    private static void caso3PedidoAChapinero() {
        DomiService s = new DomiService();
        s.registrarCliente("111", "Cliente Chapinero", "3001112233", "Chapinero", "Calle 60");
        Pedido p = s.crearPedido("111", "Documentos", false).pedido();
        verificar("3. Chapinero → Bici $3.200 · 6 min", cumple(p, TipoRepartidor.BICI, 3_200, 6));
    }

    private static void caso4PedidoATeusaquillo() {
        DomiService s = new DomiService();
        Pedido p = s.crearPedido(LAURA, "Documentos", false).pedido();
        verificar("4. Teusaquillo → Bici $4.400 · 12 min", cumple(p, TipoRepartidor.BICI, 4_400, 12));
    }

    private static void caso5PedidoAUsaquen() {
        DomiService s = new DomiService();
        Pedido p = s.crearPedido(MATEO, "Documentos", false).pedido();
        verificar("5. Usaquén → Moto $9.000 · 12 min (la bici no llega)", cumple(p, TipoRepartidor.MOTO, 9_000, 12));
    }

    private static void caso6PedidoGrandeATeusaquillo() {
        DomiService s = new DomiService();
        Pedido p = s.crearPedido(LAURA, "Nevera", true).pedido();
        verificar("6. Pedido grande a Teusaquillo → Carro $8.600 · 7,2 min", cumple(p, TipoRepartidor.CARRO, 8_600, 7.2));
    }

    private static void caso7PedidoABosa() {
        DomiService s = new DomiService();
        s.registrarCliente("222", "Cliente Bosa", "3004445566", "Bosa", "Calle 70 Sur");
        Pedido p = s.crearPedido("222", "Paquete", false).pedido();
        verificar("7. Bosa (18 km) → Carro $26.600 · 43,2 min", cumple(p, TipoRepartidor.CARRO, 26_600, 43.2));
    }

    private static void caso8BiciNoDisponible() {
        DomiService s = new DomiService();
        s.cambiarDisponibilidad("R-01");
        Pedido p = s.crearPedido(LAURA, "Documentos", false).pedido();
        verificar("8. Teusaquillo con Bici no disponible → Moto $6.000 · 6 min", cumple(p, TipoRepartidor.MOTO, 6_000, 6));
    }

    private static void caso9CancelarPedidoEntregado() {
        DomiService s = new DomiService();
        Pedido p = s.crearPedido(LAURA, "Documentos", false).pedido();
        s.entregarPedido(p.getNumero(), 5);
        boolean rechazado = lanza(IllegalStateException.class, () -> s.cancelarPedido(p.getNumero()));
        verificar("9. Cancelar un pedido ENTREGADO → error y sigue ENTREGADO",
                rechazado && p.getEstado() == EstadoPedido.ENTREGADO);
    }

    // ---------- Nivel Operación real ----------

    private static void caso10Lluvia() {
        DomiService s = new DomiService();
        s.alternarModoLluvia();
        Pedido p = s.crearPedido(LAURA, "Documentos", false).pedido();
        verificar("10. Teusaquillo con lluvia → Moto $7.200 · 6 min", cumple(p, TipoRepartidor.MOTO, 7_200, 6));
    }

    // ---------- Jefe final ----------

    private static void caso11Dron() {
        DomiService s = new DomiService();
        s.registrarRepartidor("R-04", "Dora Dron", TipoRepartidor.DRON);
        Pedido p = s.crearPedido(MATEO, "Documentos", false).pedido();
        verificar("11. Con Dron, Usaquén → Dron $7.600 · 7,2 min", cumple(p, TipoRepartidor.DRON, 7_600, 7.2));
    }

    private static void caso12DronYLluvia() {
        DomiService s = new DomiService();
        s.registrarRepartidor("R-04", "Dora Dron", TipoRepartidor.DRON);
        s.registrarCliente("111", "Cliente Chapinero", "3001112233", "Chapinero", "Calle 60");
        s.alternarModoLluvia();
        Pedido p = s.crearPedido("111", "Documentos", false).pedido();
        verificar("12. Con Dron y lluvia, Chapinero → Moto $5.400 · 3 min", cumple(p, TipoRepartidor.MOTO, 5_400, 3));
    }

    // ---------- Extras ----------

    private static void extraCalificacionInvalida() {
        DomiService s = new DomiService();
        Pedido p = s.crearPedido(LAURA, "Documentos", false).pedido();
        boolean cero = lanza(IllegalArgumentException.class, () -> s.entregarPedido(p.getNumero(), 0));
        boolean seis = lanza(IllegalArgumentException.class, () -> s.entregarPedido(p.getNumero(), 6));
        verificar("Extra · Calificación 0 y 6 se rechazan y el pedido sigue EN_CAMINO",
                cero && seis && p.getEstado() == EstadoPedido.EN_CAMINO);
    }

    private static void extraNoEliminarClienteConPedidoEnCamino() {
        DomiService s = new DomiService();
        s.crearPedido(LAURA, "Documentos", false);
        boolean rechazado = lanza(IllegalStateException.class, () -> s.eliminarCliente(LAURA));
        verificar("Extra · No se elimina un cliente con pedido EN_CAMINO", rechazado && s.listarClientes().size() == 2);
    }

    private static void extraPedidoNoSeCreaSinRepartidores() {
        DomiService s = new DomiService();
        s.cambiarDisponibilidad("R-01");
        s.cambiarDisponibilidad("R-02");
        s.cambiarDisponibilidad("R-03");
        boolean rechazado = lanza(IllegalStateException.class, () -> s.crearPedido(LAURA, "Documentos", false));
        verificar("Extra · Sin repartidores el pedido no se crea", rechazado && s.listarPedidos().isEmpty());
    }

    private static void extraCierreDelDia() {
        DomiService s = new DomiService();
        Pedido p1 = s.crearPedido(LAURA, "Uno", false).pedido();       // Bici $4.400
        Pedido p2 = s.crearPedido(MATEO, "Dos", false).pedido();       // Moto $9.000
        Pedido p3 = s.crearPedido(LAURA, "Tres", true).pedido();       // Carro $8.600
        s.entregarPedido(p1.getNumero(), 4);
        s.entregarPedido(p2.getNumero(), 5);
        s.cancelarPedido(p3.getNumero());
        ReporteCierre r = s.generarCierreDelDia();
        Repartidor estrella = r.repartidorEstrella().orElse(null);
        boolean correcto = r.totalPedidos() == 3
                && r.pedidosPorEstado().get(EstadoPedido.ENTREGADO) == 2
                && r.pedidosPorEstado().get(EstadoPedido.CANCELADO) == 1
                && r.ingresosTotales() == 13_400
                && r.ingresosPorTipo().get(TipoRepartidor.BICI) == 4_400
                && r.ingresosPorTipo().get(TipoRepartidor.MOTO) == 9_000
                && r.ingresosPorTipo().get(TipoRepartidor.CARRO) == 0
                && estrella != null && estrella.getTipo() == TipoRepartidor.MOTO;
        verificar("Extra · Cierre del día cuadra (3 pedidos, $13.400, estrella = Moto)", correcto);
    }

    // ---------- Utilidades de prueba ----------

    private static boolean cumple(Pedido p, TipoRepartidor tipo, long costo, double minutos) {
        return p.getRepartidor().getTipo() == tipo
                && p.getCosto() == costo
                && Math.abs(p.getTiempoMinutos() - minutos) < 0.05
                && p.getEstado() == EstadoPedido.EN_CAMINO
                && !p.getRepartidor().isDisponible();
    }

    private static boolean lanza(Class<? extends RuntimeException> esperada, Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (RuntimeException e) {
            return esperada.isInstance(e);
        }
    }

    private static void verificar(String nombre, boolean ok) {
        if (ok) {
            exitosos++;
        } else {
            fallidos++;
        }
        System.out.println((ok ? "  ✅ " : "  ❌ ") + nombre);
    }
}
