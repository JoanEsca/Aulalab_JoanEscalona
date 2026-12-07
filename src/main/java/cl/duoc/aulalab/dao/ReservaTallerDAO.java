package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.madel.Institucion;
import cl.duoc.aulalab.madel.ReservaTaller;
import java.sql.SQLException;
import java.util.List;

public interface ReservaTallerDAO {

    // CRUD principal (igual al profesor)
    List<ReservaTaller> obtenerTodos() throws SQLException;
    void insertar(ReservaTaller reserva) throws SQLException;
    void actualizar(ReservaTaller reserva) throws SQLException;
    void eliminar(String codigo) throws SQLException;

    // Validaciones y búsquedas exigidas por el Word (C5, C7, RF3, EA1, R3)
    ReservaTaller buscarPorCodigo(String codigo) throws SQLException;
    List<ReservaTaller> buscarPorInstitucion(String nombreInstitucion) throws SQLException;
    int contarActivasPorTipo(String tipo) throws SQLException;

    // Institución relacionada (C4, C7, RF1, RF8)
    List<Institucion> obtenerInstituciones() throws SQLException;
    Institucion buscarInstitucionPorCodigo(String codigo) throws SQLException;
    void insertarInstitucion(Institucion institucion) throws SQLException;
}
