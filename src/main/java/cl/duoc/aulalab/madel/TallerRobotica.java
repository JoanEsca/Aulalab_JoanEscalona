package cl.duoc.aulalab.madel;

/**
 * Taller de Robótica.
 * Valor: sesiones * (tarifa kit + recargo modalidad).
 */
public class TallerRobotica extends ReservaTaller {

    public static final String TIPO = "TallerRobotica";
    private static final int TARIFA_KIT_BASICO = 2000;
    private static final int TARIFA_KIT_COMPLETO = 3500;
    private static final int RECARGO_GUIADA = 0;
    private static final int RECARGO_AUTONOMA = 500;

    private String kit;
    private String modalidad;

    public TallerRobotica(String codigo, String descripcion, int cantidadSesiones, Institucion institucion,
                          String kit, String modalidad) {
        super(codigo, descripcion, cantidadSesiones, institucion);
        setKit(kit);
        setModalidad(modalidad);
    }

    public String getKit() {
        return kit;
    }

    public void setKit(String kit) {
        if (kit == null || kit.isBlank()) {
            throw new IllegalArgumentException("El kit no puede estar vacío.");
        }
        String valor = kit.trim().toLowerCase();
        if (valor.equals("basico") || valor.equals("básico")) {
            this.kit = "básico";
        } else if (valor.equals("completo")) {
            this.kit = "completo";
        } else {
            throw new IllegalArgumentException("El kit debe ser 'básico' o 'completo'.");
        }
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (modalidad == null || modalidad.isBlank()) {
            throw new IllegalArgumentException("La modalidad no puede estar vacía.");
        }
        String valor = modalidad.trim().toLowerCase();
        if (valor.equals("guiada")) {
            this.modalidad = "guiada";
        } else if (valor.equals("autonoma") || valor.equals("autónoma")) {
            this.modalidad = "autónoma";
        } else {
            throw new IllegalArgumentException("La modalidad debe ser 'guiada' o 'autónoma'.");
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        int tarifaKit = kit.equals("básico") ? TARIFA_KIT_BASICO : TARIFA_KIT_COMPLETO;
        int recargo = modalidad.equals("guiada") ? RECARGO_GUIADA : RECARGO_AUTONOMA;
        return getCantidadSesiones() * (tarifaKit + recargo);
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | " + TIPO + " | Institución: " + getInstitucion().getNombre()
                + " | Sesiones: " + getCantidadSesiones() + " | Kit: " + kit
                + " | Modalidad: " + modalidad + " | Estado: " + getEstado() + " | Valor: $" + calcularValor();
    }
}
