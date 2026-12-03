package cl.duoc.australpack.dao;

import cl.duoc.australpack.conexion.ConexionBD;
import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.model.Remitente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RemitenteDAOJdbc implements RemitenteDAO {

    private static final int ERROR_DUPLICADO = 1062;
    private static final int ERROR_REFERENCIA_ACTIVA = 1451;

    @Override
    public List<Remitente> obtenerTodos() throws PersistenciaException {
        List<Remitente> remitentes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM remitente ORDER BY nombre_completo";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                remitentes.add(mapearRemitente(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los remitentes: " + e.getMessage(), e);
        }

        return remitentes;
    }

    @Override
    public Remitente buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        String sql = "SELECT rut, nombre_completo, telefono FROM remitente WHERE rut = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearRemitente(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el remitente por RUT: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public void insertar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new PersistenciaException("El remitente no puede ser nulo.");
        }
        String sql = "INSERT INTO remitente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, remitente.getRut());
            ps.setString(2, remitente.getNombreCompleto());
            ps.setString(3, remitente.getTelefono());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el remitente.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe un remitente registrado con el RUT " + remitente.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al insertar el remitente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new PersistenciaException("El remitente no puede ser nulo.");
        }
        String sql = "UPDATE remitente SET nombre_completo = ?, telefono = ? WHERE rut = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, remitente.getNombreCompleto());
            ps.setString(2, remitente.getTelefono());
            ps.setString(3, remitente.getRut());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el remitente con RUT " + remitente.getRut() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el remitente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new PersistenciaException("El RUT del remitente es obligatorio para eliminar.");
        }
        String sql = "DELETE FROM remitente WHERE rut = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el remitente con RUT " + rut.trim().toUpperCase() + " para eliminar.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_REFERENCIA_ACTIVA) {
                throw new PersistenciaException("No se puede eliminar el remitente porque tiene envíos asociados.", e);
            }
            throw new PersistenciaException("Error al eliminar el remitente: " + e.getMessage(), e);
        }
    }

    private Remitente mapearRemitente(ResultSet rs) throws SQLException {
        return new Remitente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}
