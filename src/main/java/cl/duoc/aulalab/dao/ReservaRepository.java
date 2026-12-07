package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.dao.ReservaTallerDAO;
import cl.duoc.aulalab.madel.Institucion;
import cl.duoc.aulalab.madel.ReservaTaller;
import cl.duoc.aulalab.madel.TallerQuimica;
import cl.duoc.aulalab.madel.TallerRobotica;

import java.sql.SQLException;
import java.util.List;

public class ReservaRepository {

    private final ReservaTallerDAO dao;

    // Inyección por interfaz (EA2 / EA3)
    public ReservaRepository(ReservaTallerDAO dao) {
        this.dao = dao;
    }

    // --- Operaciones de Solicitudes ---

    public List<ReservaTaller> obtenerTodas() throws SQLException {
        return dao.obtenerTodos();
    }

    public void insertar(ReservaTaller reserva) throws SQLException {
        reserva.setEstado("Pendiente"); // C6: toda solicitud nueva inicia en Pendiente
        validarReserva(reserva, true);

        if (dao.buscarPorCodigo(reserva.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una solicitud con el código " + reserva.getCodigo() + ".");
        }

        dao.insertar(reserva);
    }

    public void actualizar(ReservaTaller reserva) throws SQLException {
        validarReserva(reserva, false);
        dao.actualizar(reserva);
    }

    public void eliminar(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar un código válido para eliminar.");
        }
        dao.eliminar(codigo);
    }

    // Sobrecarga de búsqueda (EA1 / RF3)
    public ReservaTaller buscar(String codigo) throws SQLException {
        return dao.buscarPorCodigo(codigo);
    }

    public List<ReservaTaller> buscar(Institucion institucion) throws SQLException {
        return dao.buscarPorInstitucion(institucion.getNombre());
    }

    // --- Operaciones de Institución (C4 / RF1) ---

    public List<Institucion> obtenerInstituciones() throws SQLException {
        return dao.obtenerInstituciones();
    }

    public void insertarInstitucion(Institucion institucion) throws SQLException {
        validarInstitucion(institucion);

        if (dao.buscarInstitucionPorCodigo(institucion.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una institución con el código " + institucion.getCodigo() + ".");
        }

        dao.insertarInstitucion(institucion);
    }

    // --- Validaciones de Reglas de Negocio (C1, C4, C5, C7 y Variante R3) ---

    private void validarReserva(ReservaTaller r, boolean esNueva) throws SQLException {
        if (r == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula.");
        }
        if (r.getCodigo() == null || !r.getCodigo().matches("^LAB-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato LAB-0001.");
        }
        if (r.getDescripcion() == null || r.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (r.getCantidadSesiones() < 1 || r.getCantidadSesiones() > 100) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        if (r.getInstitucion() == null) {
            throw new IllegalArgumentException("Debe asociar una institución válida.");
        }
        validarInstitucion(r.getInstitucion());

        String tipo;
        if (r instanceof TallerQuimica q) {
            tipo = "TallerQuimica";
            if (q.getParticipantes() < 1 || q.getParticipantes() > 500) {
                throw new IllegalArgumentException("Los participantes deben estar entre 1 y 500.");
            }
            if (q.getNivel() == null || (!q.getNivel().equalsIgnoreCase("inicial") && !q.getNivel().equalsIgnoreCase("avanzado"))) {
                throw new IllegalArgumentException("El nivel debe ser 'inicial' o 'avanzado'.");
            }
        } else if (r instanceof TallerRobotica rob) {
            tipo = "TallerRobotica";
            if (rob.getKit() == null || (!rob.getKit().equalsIgnoreCase("básico") && !rob.getKit().equalsIgnoreCase("completo"))) {
                throw new IllegalArgumentException("El kit debe ser 'básico' o 'completo'.");
            }
            if (rob.getModalidad() == null || (!rob.getModalidad().equalsIgnoreCase("guiada") && !rob.getModalidad().equalsIgnoreCase("autónoma"))) {
                throw new IllegalArgumentException("La modalidad debe ser 'guiada' o 'autónoma'.");
            }
        } else {
            throw new IllegalArgumentException("Tipo de taller no soportado.");
        }

        // Variante R3: máx. 10 TallerQuimica y 8 TallerRobotica activas (excluye Finalizada)
        boolean esActiva = !"Finalizada".equalsIgnoreCase(r.getEstado());
        if (esActiva) {
            boolean cuentaComoNuevaActiva = esNueva;
            if (!esNueva) {
                ReservaTaller actual = dao.buscarPorCodigo(r.getCodigo());
                if (actual != null && "Finalizada".equalsIgnoreCase(actual.getEstado())) {
                    cuentaComoNuevaActiva = true;
                }
            }
            if (cuentaComoNuevaActiva) {
                int activas = dao.contarActivasPorTipo(tipo);
                if ("TallerQuimica".equals(tipo) && activas >= 10) {
                    throw new IllegalArgumentException("Cupo máximo alcanzado (R3): ya existen 10 solicitudes activas de TallerQuimica.");
                }
                if ("TallerRobotica".equals(tipo) && activas >= 8) {
                    throw new IllegalArgumentException("Cupo máximo alcanzado (R3): ya existen 8 solicitudes activas de TallerRobotica.");
                }
            }
        }
    }

    private void validarInstitucion(Institucion inst) {
        if (inst.getCodigo() == null || !inst.getCodigo().matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El código de institución debe tener formato ENT-0001.");
        }
        if (inst.getNombre() == null || inst.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la institución es obligatorio.");
        }
        if (inst.getCorreo() == null || !inst.getCorreo().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("El correo de la institución no tiene un formato válido.");
        }
    }
}