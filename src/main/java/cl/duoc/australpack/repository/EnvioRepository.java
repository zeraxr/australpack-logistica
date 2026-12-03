package cl.duoc.australpack.repository;

import cl.duoc.australpack.dao.EnvioDAO;
import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.exception.ValidacionEnvioException;
import cl.duoc.australpack.model.Envio;
import java.util.ArrayList;
import java.util.List;

public class EnvioRepository {

    private final EnvioDAO envioDAO;

    public EnvioRepository(EnvioDAO envioDAO) {
        if (envioDAO == null) {
            throw new IllegalArgumentException("El DAO de envíos es obligatorio.");
        }
        this.envioDAO = envioDAO;
    }

    public List<Envio> obtenerTodos() throws PersistenciaException {
        return envioDAO.obtenerTodos();
    }

    public Envio buscarPorCodigo(String codigoEnvio) throws PersistenciaException {
        if (codigoEnvio == null || codigoEnvio.isBlank()) {
            return null;
        }
        return envioDAO.buscarPorCodigo(codigoEnvio.trim());
    }

    public void registrar(Envio envio) throws PersistenciaException {
        if (envio == null) {
            throw new ValidacionEnvioException("El envío es obligatorio.");
        }
        if (envioDAO.buscarPorCodigo(envio.getCodigoEnvio()) != null) {
            throw new ValidacionEnvioException("Ya existe un envío registrado con el código " + envio.getCodigoEnvio() + ".");
        }
        envioDAO.insertar(envio);
    }

    public void actualizar(Envio envio) throws PersistenciaException {
        if (envio == null) {
            throw new ValidacionEnvioException("El envío es obligatorio.");
        }
        envioDAO.actualizar(envio);
    }

    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new ValidacionEnvioException("El identificador del envío debe ser mayor que cero.");
        }
        envioDAO.eliminar(id);
    }

    public List<Envio> filtrar(List<Envio> envios, String criterio) {
        List<Envio> resultado = new ArrayList<>();
        if (envios == null) {
            return resultado;
        }
        if (criterio == null || criterio.isBlank()) {
            resultado.addAll(envios);
            return resultado;
        }
        String filtro = criterio.trim().toLowerCase();
        for (Envio envio : envios) {
            if (coincideCriterio(envio, filtro)) {
                resultado.add(envio);
            }
        }
        return resultado;
    }

    private boolean coincideCriterio(Envio envio, String filtro) {
        if (envio == null) {
            return false;
        }
        if (envio.getCodigoEnvio() != null && envio.getCodigoEnvio().toLowerCase().contains(filtro)) {
            return true;
        }
        if (envio.getDestinatario() != null && envio.getDestinatario().toLowerCase().contains(filtro)) {
            return true;
        }
        if (envio.getRemitente() != null) {
            String nombre = envio.getRemitente().getNombreCompleto();
            String rut = envio.getRemitente().getRut();
            if (nombre != null && nombre.toLowerCase().contains(filtro)) {
                return true;
            }
            if (rut != null && rut.toLowerCase().contains(filtro)) {
                return true;
            }
        }
        return false;
    }
}
