package app;

import java.util.List;
import java.util.NoSuchElementException;
import modelo.Cliente;
import modelo.Pedido;
import modelo.Repartidor;
import modelo.TipoRepartidor;
import servicio.Cotizacion;
import servicio.DomiService;
import servicio.ReporteCierre;
import servicio.ResultadoPedido;

/**
 * Menú del operador. Pregunta y muestra; las decisiones las toma el servicio.
 * Cada opción se ejecuta dentro de un try/catch: un error se informa y el menú vuelve a empezar.
 */
class MenuOperador {

    private final DomiService servicio;
    private final Consola consola;

    MenuOperador(DomiService servicio, Consola consola) {
        this.servicio = servicio;
        this.consola = consola;
    }

    void ejecutar() {
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            try {
                continuar = procesar(consola.leerEntero("Opción: "));
            } catch (IllegalArgumentException | IllegalStateException e) {
                consola.mostrarError(e.getMessage());
            } catch (NoSuchElementException e) {
                consola.mostrar("\nSe cerró la entrada de datos. Hasta luego.");
                continuar = false;
            } catch (RuntimeException e) {
                consola.mostrarError("Ocurrió un error inesperado (" + e.getClass().getSimpleName()
                        + "). El sistema sigue funcionando.");
            }
        }
    }

    private boolean procesar(int opcion) {
        switch (opcion) {
            case 1 -> registrarCliente();
            case 2 -> listarClientes();
            case 3 -> editarCliente();
            case 4 -> eliminarCliente();
            case 5 -> registrarRepartidor();
            case 6 -> listarRepartidores();
            case 7 -> cambiarDisponibilidad();
            case 8 -> crearPedido();
            case 9 -> entregarPedido();
            case 10 -> cancelarPedido();
            case 11 -> listarPedidos();
            case 12 -> alternarLluvia();
            case 13 -> cierreDelDia();
            case 0 -> {
                consola.mostrar("Hasta luego. ¡Buen turno!");
                return false;
            }
            default -> throw new IllegalArgumentException("La opción " + opcion + " no existe en el menú.");
        }
        return true;
    }

    // ---------- Menú ----------

    private void mostrarMenu() {
        consola.mostrar("");
        consola.mostrar("══════════════════ DOMI · OPERADOR ══════════════════");
        if (servicio.isModoLluvia()) {
            consola.mostrar("🌧  MODO LLUVIA ACTIVO");
        }
        consola.mostrar(" CLIENTES      1. Registrar        2. Listar");
        consola.mostrar("               3. Editar           4. Eliminar");
        consola.mostrar(" REPARTIDORES  5. Registrar        6. Listar");
        consola.mostrar("               7. Cambiar disponibilidad");
        consola.mostrar(" PEDIDOS       8. Crear pedido (cotiza y asigna)");
        consola.mostrar("               9. Entregar         10. Cancelar");
        consola.mostrar("               11. Listar pedidos");
        consola.mostrar(" OPERACIÓN     12. Activar / desactivar lluvia");
        consola.mostrar("               13. Cierre del día");
        consola.mostrar(" 0. Salir");
        consola.mostrar("═════════════════════════════════════════════════════");
    }

    // ---------- Clientes ----------

    private void registrarCliente() {
        consola.mostrar("Barrios con cobertura: " + String.join(", ", servicio.listarBarrios()));
        String cedula = consola.leerTexto("Cédula: ");
        String nombre = consola.leerTexto("Nombre: ");
        String telefono = consola.leerTexto("Teléfono: ");
        String barrio = consola.leerTexto("Barrio: ");
        String direccion = consola.leerTexto("Dirección: ");
        Cliente cliente = servicio.registrarCliente(cedula, nombre, telefono, barrio, direccion);
        consola.mostrarExito("Cliente registrado: " + cliente.getNombre());
    }

    private void listarClientes() {
        List<Cliente> clientes = servicio.listarClientes();
        if (clientes.isEmpty()) {
            consola.mostrar("No hay clientes registrados.");
            return;
        }
        consola.mostrar("--- Clientes (" + clientes.size() + ") ---");
        clientes.forEach(c -> consola.mostrar(" " + c));
    }

    private void editarCliente() {
        Cliente cliente = servicio.buscarCliente(consola.leerTexto("Cédula del cliente: "));
        consola.mostrar("Editando a " + cliente.getNombre() + ". Presione Enter para dejar un dato como está.");
        String telefono = consola.leerTextoOpcional("Teléfono [" + cliente.getTelefono() + "]: ");
        String barrio = consola.leerTextoOpcional("Barrio [" + cliente.getBarrio() + "]: ");
        String direccion = consola.leerTextoOpcional("Dirección [" + cliente.getDireccion() + "]: ");
        servicio.editarCliente(cliente.getCedula(), telefono, barrio, direccion);
        consola.mostrarExito("Cliente actualizado.");
    }

    private void eliminarCliente() {
        Cliente cliente = servicio.buscarCliente(consola.leerTexto("Cédula del cliente: "));
        if (consola.leerSiNo("¿Eliminar a " + cliente.getNombre() + "? (s/n): ")) {
            servicio.eliminarCliente(cliente.getCedula());
            consola.mostrarExito("Cliente eliminado.");
        } else {
            consola.mostrar("Operación cancelada.");
        }
    }

    // ---------- Repartidores ----------

    private void registrarRepartidor() {
        String codigo = consola.leerTexto("Código (ej. R-04): ");
        String nombre = consola.leerTexto("Nombre: ");
        TipoRepartidor tipo = leerTipoRepartidor();
        Repartidor repartidor = servicio.registrarRepartidor(codigo, nombre, tipo);
        consola.mostrarExito("Repartidor registrado: " + repartidor);
    }

    /** Las opciones salen de TipoRepartidor.values(): un tipo nuevo aparece aquí sin tocar este código. */
    private TipoRepartidor leerTipoRepartidor() {
        TipoRepartidor[] tipos = TipoRepartidor.values();
        for (int i = 0; i < tipos.length; i++) {
            consola.mostrar("  " + (i + 1) + ". " + tipos[i].getEtiqueta());
        }
        String respuesta = consola.leerTexto("Tipo (número o nombre): ").strip();
        if (respuesta.matches("\\d+")) {
            int indice = Integer.parseInt(respuesta);
            if (indice >= 1 && indice <= tipos.length) {
                return tipos[indice - 1];
            }
            throw new IllegalArgumentException("El tipo " + indice + " no existe.");
        }
        return TipoRepartidor.desdeTexto(respuesta);
    }

    private void listarRepartidores() {
        List<Repartidor> repartidores = servicio.listarRepartidores();
        if (repartidores.isEmpty()) {
            consola.mostrar("No hay repartidores registrados.");
            return;
        }
        consola.mostrar(String.format("%-7s %-20s %-7s %-14s %s",
                "Código", "Nombre", "Tipo", "Disponible", "Calificación"));
        for (Repartidor r : repartidores) {
            consola.mostrar(String.format("%-7s %-20s %-7s %-14s %s",
                    r.getCodigo(), r.getNombre(), r.getTipo().getEtiqueta(),
                    r.isDisponible() ? "Sí" : "No",
                    Formato.promedio(r.obtenerPromedio(), r.getCantidadCalificaciones())));
        }
    }

    private void cambiarDisponibilidad() {
        Repartidor repartidor = servicio.cambiarDisponibilidad(consola.leerTexto("Código del repartidor: "));
        consola.mostrarExito(repartidor.getNombre() + " ahora está "
                + (repartidor.isDisponible() ? "DISPONIBLE" : "NO DISPONIBLE") + ".");
    }

    // ---------- Pedidos ----------

    private void crearPedido() {
        Cliente cliente = servicio.buscarCliente(consola.leerTexto("Cédula del cliente: "));
        String descripcion = consola.leerTexto("Descripción del pedido: ");
        boolean grande = consola.leerSiNo("¿Es un pedido grande? (s/n): ");

        ResultadoPedido resultado = servicio.crearPedido(cliente.getCedula(), descripcion, grande);
        Pedido pedido = resultado.pedido();

        consola.mostrar("");
        consola.mostrar("Cotizando pedido para " + cliente.getNombre() + " · " + cliente.getBarrio()
                + " (" + Formato.km(pedido.getKm()) + ")");
        for (Cotizacion c : resultado.cotizaciones()) {
            consola.mostrar(String.format("  %-34s %9s  %s",
                    c.repartidor(), Formato.moneda(c.costo()), Formato.minutos(c.minutos())));
        }
        consola.mostrarExito("Pedido #" + pedido.getNumero() + " asignado a " + pedido.getRepartidor()
                + " · " + pedido.getEstado());
        consola.mostrar("  Costo: " + Formato.moneda(pedido.getCosto())
                + " · Tiempo estimado: " + Formato.minutos(pedido.getTiempoMinutos()));
    }

    private void entregarPedido() {
        int numero = consola.leerEntero("Número del pedido: ");
        servicio.verificarPuedeEntregarse(numero);
        int calificacion = consola.leerEntero("Calificación del cliente al repartidor (1 a 5): ");
        Pedido pedido = servicio.entregarPedido(numero, calificacion);
        consola.mostrarExito("Pedido #" + pedido.getNumero() + " ENTREGADO. "
                + pedido.getRepartidor().getNombre() + " vuelve a estar disponible.");
    }

    private void cancelarPedido() {
        Pedido pedido = servicio.cancelarPedido(consola.leerEntero("Número del pedido: "));
        consola.mostrarExito("Pedido #" + pedido.getNumero() + " CANCELADO. "
                + pedido.getRepartidor().getNombre() + " vuelve a estar disponible.");
    }

    private void listarPedidos() {
        List<Pedido> pedidos = servicio.listarPedidos();
        if (pedidos.isEmpty()) {
            consola.mostrar("No hay pedidos registrados.");
            return;
        }
        consola.mostrar(String.format("%-4s %-16s %-30s %-10s %-9s %s",
                "#", "Cliente", "Repartidor", "Costo", "Tiempo", "Estado"));
        for (Pedido p : pedidos) {
            consola.mostrar(String.format("%-4d %-16s %-30s %-10s %-9s %s",
                    p.getNumero(), p.getCliente().getNombre(), p.getRepartidor(),
                    Formato.moneda(p.getCosto()), Formato.minutos(p.getTiempoMinutos()), p.getEstado()));
        }
    }

    // ---------- Operación ----------

    private void alternarLluvia() {
        boolean activo = servicio.alternarModoLluvia();
        consola.mostrarExito(activo
                ? "Modo lluvia ACTIVADO: las bicis y drones no salen y los costos suben 20 %."
                : "Modo lluvia DESACTIVADO.");
    }

    private void cierreDelDia() {
        ReporteCierre reporte = servicio.generarCierreDelDia();
        consola.mostrar("");
        consola.mostrar("══════════════ CIERRE DEL DÍA ══════════════");
        consola.mostrar("Total de pedidos: " + reporte.totalPedidos());
        reporte.pedidosPorEstado().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .forEach(e -> consola.mostrar("  " + e.getKey() + ": " + e.getValue()));
        consola.mostrar("Ingresos del día (solo ENTREGADOS): " + Formato.moneda(reporte.ingresosTotales()));
        consola.mostrar("Ingresos por tipo de repartidor:");
        reporte.ingresosPorTipo().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .forEach(e -> consola.mostrar("  " + e.getKey().getEtiqueta() + ": " + Formato.moneda(e.getValue())));
        consola.mostrar(reporte.repartidorEstrella()
                .map(r -> "⭐ Repartidor estrella: " + r + " · "
                        + Formato.promedio(r.obtenerPromedio(), r.getCantidadCalificaciones()))
                .orElse("⭐ Repartidor estrella: aún no hay calificaciones."));
        consola.mostrar("═════════════════════════════════════════");
    }
}
