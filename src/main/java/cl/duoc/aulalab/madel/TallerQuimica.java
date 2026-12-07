package cl.duoc.aulalab.madel;

/**
 * Taller de Química.
 * Valor: sesiones * participantes * tarifa ($50 inicial, $150 avanzado).
 */
public class TallerQuimica extends ReservaTaller {

    public static final String TIPO = "TallerQuimica";
    private static final int TARIFA_INICIAL = 50;
    private static final int TARIFA_AVANZADO = 150;

    private int participantes;
    private String nivel;

    public TallerQuimica(String codigo, String descripcion, int cantidadSesiones, Institucion institucion,
                         int participantes, String nivel) {
        super(codigo, descripcion, cantidadSesiones, institucion);
        setParticipantes(participantes);
        setNivel(nivel);
    }

    public int getParticipantes() {
        return participantes;
    }

    public void setParticipantes(int participantes) {
        if (participantes < 1 || participantes > 500) {
            throw new IllegalArgumentException("Los participantes deben estar entre 1 y 500.");
        }
        this.participantes = participantes;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null || nivel.isBlank()) {
            throw new IllegalArgumentException("El nivel no puede estar vacío.");
        }
        String valor = nivel.trim().toLowerCase();
        if (!valor.equals("inicial") && !valor.equals("avanzado")) {
            throw new IllegalArgumentException("El nivel debe ser 'inicial' o 'avanzado'.");
        }
        this.nivel = valor;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        int tarifa = nivel.equals("inicial") ? TARIFA_INICIAL : TARIFA_AVANZADO;
        return getCantidadSesiones() * participantes * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | " + TIPO + " | Institución: " + getInstitucion().getNombre()
                + " | Sesiones: " + getCantidadSesiones() + " | Participantes: " + participantes
                + " | Nivel: " + nivel + " | Estado: " + getEstado() + " | Valor: $" + calcularValor();
    }
}