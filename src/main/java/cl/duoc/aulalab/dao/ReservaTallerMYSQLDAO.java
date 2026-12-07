package cl.duoc.aulalab.dao;



import cl.duoc.aulalab.conexion.ConexionBD;
import cl.duoc.aulalab.madel.Institucion;
import cl.duoc.aulalab.madel.ReservaTaller;
import cl.duoc.aulalab.madel.TallerQuimica;
import cl.duoc.aulalab.madel.TallerRobotica;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaTallerMYSQLDAO implements ReservaTallerDAO {

    private static final String SELECT_BASE =
            "SELECT r.*, i.nombre AS inst_nombre, i.correo AS inst_correo " +
                    "FROM reserva_taller r " +
                    "INNER JOIN institucion i ON r.codigo_institucion = i.codigo ";

    @Override
    public List<ReservaTaller> obtenerTodos() throws SQLException {
        List<ReservaTaller> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY r.codigo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    @Override
    public void insertar(ReservaTaller reserva) throws SQLException {
        String sql = "INSERT INTO reserva_taller " +
                "(codigo, tipo, descripcion, cantidad_sesiones, estado, codigo_institucion, participantes, nivel, kit, modalidad) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getTipo());
            ps.setString(3, reserva.getDescripcion());
            ps.setInt(4, reserva.getCantidadSesiones());
            ps.setString(5, reserva.getEstado());
            ps.setString(6, reserva.getInstitucion().getCodigo());

            if (reserva instanceof TallerQuimica q) {
                ps.setInt(7, q.getParticipantes());
                ps.setString(8, q.getNivel());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else if (reserva instanceof TallerRobotica r) {
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, r.getKit());
                ps.setString(10, r.getModalidad());
            }

            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(ReservaTaller reserva) throws SQLException {
        String sql = "UPDATE reserva_taller SET " +
                "tipo = ?, descripcion = ?, cantidad_sesiones = ?, estado = ?, codigo_institucion = ?, " +
                "participantes = ?, nivel = ?, kit = ?, modalidad = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reserva.getTipo());
            ps.setString(2, reserva.getDescripcion());
            ps.setInt(3, reserva.getCantidadSesiones());
            ps.setString(4, reserva.getEstado());
            ps.setString(5, reserva.getInstitucion().getCodigo());

            if (reserva instanceof TallerQuimica q) {
                ps.setInt(6, q.getParticipantes());
                ps.setString(7, q.getNivel());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (reserva instanceof TallerRobotica r) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, r.getKit());
                ps.setString(9, r.getModalidad());
            }

            ps.setString(10, reserva.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró la solicitud " + reserva.getCodigo() + " para actualizar.");
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM reserva_taller WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró la solicitud " + codigo + " para eliminar.");
            }
        }
    }

    @Override
    public ReservaTaller buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + "WHERE r.codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearReserva(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<ReservaTaller> buscarPorInstitucion(String nombreInstitucion) throws SQLException {
        List<ReservaTaller> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE LOWER(i.nombre) LIKE LOWER(?) ORDER BY r.codigo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + nombreInstitucion.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public int contarActivasPorTipo(String tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reserva_taller WHERE tipo = ? AND estado <> 'Finalizada'";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public List<Institucion> obtenerInstituciones() throws SQLException {
        List<Institucion> lista = new ArrayList<>();
        String sql = "SELECT * FROM institucion ORDER BY nombre";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Institucion(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
        }
        return lista;
    }

    @Override
    public Institucion buscarInstitucionPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM institucion WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Institucion(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public void insertarInstitucion(Institucion institucion) throws SQLException {
        String sql = "INSERT INTO institucion (codigo, nombre, correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, institucion.getCodigo());
            ps.setString(2, institucion.getNombre());
            ps.setString(3, institucion.getCorreo());
            ps.executeUpdate();
        }
    }

    private ReservaTaller mapearReserva(ResultSet rs) throws SQLException {
        Institucion inst = new Institucion(
                rs.getString("codigo_institucion"),
                rs.getString("inst_nombre"),
                rs.getString("inst_correo")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int sesiones = rs.getInt("cantidad_sesiones");
        String estado = rs.getString("estado");

        ReservaTaller reserva;
        if (TallerQuimica.TIPO.equals(tipo)) {
            reserva = new TallerQuimica(
                    codigo, descripcion, sesiones, inst,
                    rs.getInt("participantes"),
                    rs.getString("nivel")
            );
        } else {
            reserva = new TallerRobotica(
                    codigo, descripcion, sesiones, inst,
                    rs.getString("kit"),
                    rs.getString("modalidad")
            );
        }
        reserva.setEstado(estado);
        return reserva;
    }
}