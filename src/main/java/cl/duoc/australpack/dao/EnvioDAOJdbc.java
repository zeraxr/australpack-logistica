package cl.duoc.australpack.dao;

import cl.duoc.australpack.conexion.ConexionBD;
import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.model.CargaPaletizada;
import cl.duoc.australpack.model.CargaRefrigerada;
import cl.duoc.australpack.model.Envio;
import cl.duoc.australpack.model.EstadoEnvio;
import cl.duoc.australpack.model.PaqueteEstandar;
import cl.duoc.australpack.model.Remitente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAOJdbc implements EnvioDAO {

    private static final int TIPO_PAQUETE_ESTANDAR = 1;
    private static final int TIPO_CARGA_REFRIGERADA = 2;
    private static final int TIPO_CARGA_PALETIZADA = 3;
    private static final int ERROR_DUPLICADO = 1062;
    private static final int ERROR_CLAVE_FORANEA = 1452;

    private static final String SQL_BASE_SELECT =
            "SELECT e.id, e.codigo_envio, e.id_tipo, e.id_estado, e.destinatario, e.destino_ciudad, e.peso_kg, "
                    + "ee.descripcion AS estado_descripcion, "
                    + "r.rut AS remitente_rut, r.nombre_completo AS remitente_nombre, r.telefono AS remitente_telefono, "
                    + "pe.tipo_embalaje, cr.temperatura_c, cp.cantidad_pallets "
                    + "FROM envio e "
                    + "INNER JOIN remitente r ON e.remitente_rut = r.rut "
                    + "INNER JOIN tipo_envio te ON e.id_tipo = te.id_tipo "
                    + "INNER JOIN estado_envio ee ON e.id_estado = ee.id_estado "
                    + "LEFT JOIN paquete_estandar pe ON e.id = pe.envio_id "
                    + "LEFT JOIN carga_refrigerada cr ON e.id = cr.envio_id "
                    + "LEFT JOIN carga_paletizada cp ON e.id = cp.envio_id";

    @Override
    public List<Envio> obtenerTodos() throws PersistenciaException {
        List<Envio> envios = new ArrayList<>();
        String sql = SQL_BASE_SELECT + " ORDER BY e.id";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                envios.add(mapearEnvio(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los envíos: " + e.getMessage(), e);
        }

        return envios;
    }

    @Override
    public Envio buscarPorCodigo(String codigoEnvio) throws PersistenciaException {
        if (codigoEnvio == null || codigoEnvio.isBlank()) {
            return null;
        }
        String sql = SQL_BASE_SELECT + " WHERE e.codigo_envio = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, codigoEnvio.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEnvio(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el envío por código: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public void insertar(Envio envio) throws PersistenciaException {
        if (envio == null) {
            throw new PersistenciaException("El envío no puede ser nulo.");
        }
        String sqlEnvio = "INSERT INTO envio "
                + "(codigo_envio, id_tipo, id_estado, remitente_rut, destinatario, destino_ciudad, peso_kg) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection cnx = null;
        try {
            cnx = ConexionBD.getConnection();
            cnx.setAutoCommit(false);

            try (PreparedStatement ps = cnx.prepareStatement(sqlEnvio, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, envio.getCodigoEnvio());
                ps.setInt(2, obtenerIdTipo(envio));
                ps.setInt(3, obtenerIdEstado(envio.getEstado()));
                ps.setString(4, envio.getRemitente().getRut());
                ps.setString(5, envio.getDestinatario());
                ps.setString(6, envio.getDestinoCiudad());
                ps.setDouble(7, envio.getPesoKg());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el registro principal del envío.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        envio.setId(keys.getInt(1));
                    } else {
                        throw new PersistenciaException("No se pudo obtener el identificador generado para el envío.");
                    }
                }
            }

            insertarDetalleSubtipo(cnx, envio);
            cnx.commit();
        } catch (PersistenciaException e) {
            hacerRollback(cnx);
            throw e;
        } catch (SQLException e) {
            hacerRollback(cnx);
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new PersistenciaException("Ya existe un envío registrado con el código " + envio.getCodigoEnvio() + ".", e);
            }
            if (e.getErrorCode() == ERROR_CLAVE_FORANEA) {
                throw new PersistenciaException("El remitente asociado no existe en la base de datos.", e);
            }
            throw new PersistenciaException("Error al insertar el envío: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(cnx);
        }
    }

    @Override
    public void actualizar(Envio envio) throws PersistenciaException {
        if (envio == null) {
            throw new PersistenciaException("El envío no puede ser nulo.");
        }
        String sqlEnvio = "UPDATE envio SET id_estado = ?, remitente_rut = ?, destinatario = ?, "
                + "destino_ciudad = ?, peso_kg = ? WHERE id = ?";

        Connection cnx = null;
        try {
            cnx = ConexionBD.getConnection();
            cnx.setAutoCommit(false);

            try (PreparedStatement ps = cnx.prepareStatement(sqlEnvio)) {
                ps.setInt(1, obtenerIdEstado(envio.getEstado()));
                ps.setString(2, envio.getRemitente().getRut());
                ps.setString(3, envio.getDestinatario());
                ps.setString(4, envio.getDestinoCiudad());
                ps.setDouble(5, envio.getPesoKg());
                ps.setInt(6, envio.getId());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el envío con ID " + envio.getId() + " para actualizar.");
                }
            }

            actualizarDetalleSubtipo(cnx, envio);
            cnx.commit();
        } catch (PersistenciaException e) {
            hacerRollback(cnx);
            throw e;
        } catch (SQLException e) {
            hacerRollback(cnx);
            if (e.getErrorCode() == ERROR_CLAVE_FORANEA) {
                throw new PersistenciaException("El remitente asociado no existe en la base de datos.", e);
            }
            throw new PersistenciaException("Error al actualizar el envío: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(cnx);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM envio WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el envío con ID " + id + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el envío: " + e.getMessage(), e);
        }
    }

    private void insertarDetalleSubtipo(Connection cnx, Envio envio) throws SQLException, PersistenciaException {
        if (envio instanceof PaqueteEstandar paquete) {
            String sql = "INSERT INTO paquete_estandar (envio_id, tipo_embalaje) VALUES (?, ?)";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, envio.getId());
                ps.setString(2, paquete.getTipoEmbalaje());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el detalle del paquete estándar.");
                }
            }
        } else if (envio instanceof CargaRefrigerada refrigerada) {
            String sql = "INSERT INTO carga_refrigerada (envio_id, temperatura_c) VALUES (?, ?)";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, envio.getId());
                ps.setInt(2, refrigerada.getTemperaturaC());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el detalle de la carga refrigerada.");
                }
            }
        } else if (envio instanceof CargaPaletizada paletizada) {
            String sql = "INSERT INTO carga_paletizada (envio_id, cantidad_pallets) VALUES (?, ?)";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, envio.getId());
                ps.setInt(2, paletizada.getCantidadPallets());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el detalle de la carga paletizada.");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de envío no soportado.");
        }
    }

    private void actualizarDetalleSubtipo(Connection cnx, Envio envio) throws SQLException, PersistenciaException {
        if (envio instanceof PaqueteEstandar paquete) {
            String sql = "UPDATE paquete_estandar SET tipo_embalaje = ? WHERE envio_id = ?";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setString(1, paquete.getTipoEmbalaje());
                ps.setInt(2, envio.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el detalle del paquete estándar para actualizar.");
                }
            }
        } else if (envio instanceof CargaRefrigerada refrigerada) {
            String sql = "UPDATE carga_refrigerada SET temperatura_c = ? WHERE envio_id = ?";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, refrigerada.getTemperaturaC());
                ps.setInt(2, envio.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el detalle de la carga refrigerada para actualizar.");
                }
            }
        } else if (envio instanceof CargaPaletizada paletizada) {
            String sql = "UPDATE carga_paletizada SET cantidad_pallets = ? WHERE envio_id = ?";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setInt(1, paletizada.getCantidadPallets());
                ps.setInt(2, envio.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el detalle de la carga paletizada para actualizar.");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de envío no soportado.");
        }
    }

    private Envio mapearEnvio(ResultSet rs) throws SQLException, PersistenciaException {
        int id = rs.getInt("id");
        String codigoEnvio = rs.getString("codigo_envio");
        int idTipo = rs.getInt("id_tipo");
        String destinatario = rs.getString("destinatario");
        String destinoCiudad = rs.getString("destino_ciudad");
        double pesoKg = rs.getDouble("peso_kg");
        EstadoEnvio estado = EstadoEnvio.desdeDescripcion(rs.getString("estado_descripcion"));
        Remitente remitente = new Remitente(
                rs.getString("remitente_rut"),
                rs.getString("remitente_nombre"),
                rs.getString("remitente_telefono")
        );

        switch (idTipo) {
            case TIPO_PAQUETE_ESTANDAR:
                return new PaqueteEstandar(
                        id, codigoEnvio, destinatario, destinoCiudad, pesoKg,
                        estado, remitente, rs.getString("tipo_embalaje")
                );
            case TIPO_CARGA_REFRIGERADA:
                return new CargaRefrigerada(
                        id, codigoEnvio, destinatario, destinoCiudad, pesoKg,
                        estado, remitente, rs.getInt("temperatura_c")
                );
            case TIPO_CARGA_PALETIZADA:
                return new CargaPaletizada(
                        id, codigoEnvio, destinatario, destinoCiudad, pesoKg,
                        estado, remitente, rs.getInt("cantidad_pallets")
                );
            default:
                throw new PersistenciaException("Tipo de envío desconocido en base de datos: " + idTipo);
        }
    }

    private int obtenerIdTipo(Envio envio) throws PersistenciaException {
        if (envio instanceof PaqueteEstandar) {
            return TIPO_PAQUETE_ESTANDAR;
        }
        if (envio instanceof CargaRefrigerada) {
            return TIPO_CARGA_REFRIGERADA;
        }
        if (envio instanceof CargaPaletizada) {
            return TIPO_CARGA_PALETIZADA;
        }
        throw new PersistenciaException("Tipo de envío no soportado.");
    }

    private int obtenerIdEstado(EstadoEnvio estado) throws PersistenciaException {
        if (estado == null) {
            throw new PersistenciaException("El estado del envío es obligatorio.");
        }
        switch (estado) {
            case RECEPCIONADO:
                return 1;
            case EN_TRANSITO:
                return 2;
            case EN_REPARTO:
                return 3;
            case ENTREGADO:
                return 4;
            default:
                throw new PersistenciaException("Estado de envío no reconocido: " + estado);
        }
    }

    private void hacerRollback(Connection cnx) {
        if (cnx != null) {
            try {
                cnx.rollback();
            } catch (SQLException e) {
            }
        }
    }
}
