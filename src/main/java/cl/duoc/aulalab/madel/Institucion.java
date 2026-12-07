package cl.duoc.aulalab.madel;

/**
 * Entidad relacionada que solicita los talleres científicos.
 */
public class Institucion {

    private final String codigo;
    private String nombre;
    private String correo;

    public Institucion(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.trim().matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El código de institución debe tener formato ENT-0001.");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la institución no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank() || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("El correo de la institución es obligatorio y debe ser válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
