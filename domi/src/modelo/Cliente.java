package modelo;

/**
 * Cliente de Domi. Se valida a sí mismo: no puede existir un cliente con datos inválidos.
 * La cédula es su identidad, por eso no tiene setter.
 */
public final class Cliente {

    private static final int TELEFONO_MIN_DIGITOS = 7;
    private static final int TELEFONO_MAX_DIGITOS = 10;

    private final String cedula;
    private String nombre;
    private String telefono;
    private String barrio;
    private String direccion;

    public Cliente(String cedula, String nombre, String telefono, String barrio, String direccion) {
        this.cedula = Validaciones.textoObligatorio(cedula, "cédula");
        setNombre(nombre);
        setTelefono(telefono);
        setBarrio(barrio);
        setDireccion(direccion);
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validaciones.textoObligatorio(nombre, "nombre");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = validarTelefono(telefono);
    }

    public String getBarrio() {
        return barrio;
    }

    /** Solo valida que no esté vacío; que el barrio tenga cobertura lo decide el servicio. */
    public void setBarrio(String barrio) {
        this.barrio = Validaciones.textoObligatorio(barrio, "barrio");
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = Validaciones.textoObligatorio(direccion, "dirección");
    }

    /**
     * Actualiza teléfono, barrio y dirección de forma atómica:
     * si cualquiera de los tres es inválido, no se cambia ninguno.
     */
    public void actualizarContacto(String telefono, String barrio, String direccion) {
        String telefonoValido = validarTelefono(telefono);
        String barrioValido = Validaciones.textoObligatorio(barrio, "barrio");
        String direccionValida = Validaciones.textoObligatorio(direccion, "dirección");
        this.telefono = telefonoValido;
        this.barrio = barrioValido;
        this.direccion = direccionValida;
    }

    private static String validarTelefono(String telefono) {
        String limpio = Validaciones.textoObligatorio(telefono, "teléfono");
        if (limpio.length() < TELEFONO_MIN_DIGITOS || limpio.length() > TELEFONO_MAX_DIGITOS) {
            throw new IllegalArgumentException("El teléfono debe tener entre " + TELEFONO_MIN_DIGITOS
                    + " y " + TELEFONO_MAX_DIGITOS + " dígitos.");
        }
        for (char c : limpio.toCharArray()) {
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("El teléfono solo puede contener números.");
            }
        }
        return limpio;
    }

    @Override
    public String toString() {
        return nombre + " · CC " + cedula + " · Tel " + telefono + " · " + barrio + " · " + direccion;
    }
}
