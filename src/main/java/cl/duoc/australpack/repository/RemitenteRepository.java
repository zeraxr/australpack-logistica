package cl.duoc.australpack.repository;

import cl.duoc.australpack.dao.RemitenteDAO;
import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.exception.ValidacionEnvioException;
import cl.duoc.australpack.model.Remitente;
import java.util.List;

public class RemitenteRepository {

    private final RemitenteDAO remitenteDAO;

    public RemitenteRepository(RemitenteDAO remitenteDAO) {
        if (remitenteDAO == null) {
            throw new IllegalArgumentException("El DAO de remitentes es obligatorio.");
        }
        this.remitenteDAO = remitenteDAO;
    }

    public List<Remitente> obtenerTodos() throws PersistenciaException {
        return remitenteDAO.obtenerTodos();
    }

    public Remitente buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        return remitenteDAO.buscarPorRut(rut.trim().toUpperCase());
    }

    public void registrar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new ValidacionEnvioException("El remitente es obligatorio.");
        }
        if (remitenteDAO.buscarPorRut(remitente.getRut()) != null) {
            throw new ValidacionEnvioException("Ya existe un remitente registrado con el RUT " + remitente.getRut() + ".");
        }
        remitenteDAO.insertar(remitente);
    }

    public void actualizar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new ValidacionEnvioException("El remitente es obligatorio.");
        }
        remitenteDAO.actualizar(remitente);
    }

    public void eliminar(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionEnvioException("El RUT del remitente es obligatorio.");
        }
        remitenteDAO.eliminar(rut.trim().toUpperCase());
    }
}
