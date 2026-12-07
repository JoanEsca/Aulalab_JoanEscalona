package cl.duoc.aulalab.madel;

/**
 * Datos comunes de todas las solicitudes de talleres.
 * Toda solicitud nueva inicia en estado "Pendiente" y su código es inmutable.
 */
public abstract class ReservaTaller implements Resumen{

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_FINALIZADA = "Finalizada";

    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Institucion institucion;

    protected ReservaTaller(String codigo, String descripcion, int cantidadSesiones, Institucion institucion) {
        if (codigo == null || !codigo.trim().matches("^LAB-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato LAB-0001.");
        }
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setCantidadSesiones(cantidadSesiones);
        setInstitucion(institucion);
        this.estado = ESTADO_PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        if (cantidadSesiones < 1 || cantidadSesiones > 100) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        this.cantidadSesiones = cantidadSesiones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null ||
                (!estado.equals(ESTADO_PENDIENTE) &&
                        !estado.equals(ESTADO_EN_PROCESO) &&
                        !estado.equals(ESTADO_FINALIZADA))) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {
        if (institucion == null) {
            throw new IllegalArgumentException("Debe asociar una institución válida.");
        }
        this.institucion = institucion;
    }

    /** @return tipo del registro: "TallerQuimica" o "TallerRobotica". */
    public abstract String getTipo();

    /** @return costo total del taller en pesos chilenos. */
    public abstract int calcularValor();
}