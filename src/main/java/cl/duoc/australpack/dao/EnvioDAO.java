package cl.duoc.australpack.dao;

import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.model.Envio;
import java.util.List;

public interface EnvioDAO {

    List<Envio> obtenerTodos() throws PersistenciaException;

    Envio buscarPorCodigo(String codigoEnvio) throws PersistenciaException;

    void insertar(Envio envio) throws PersistenciaException;

    void actualizar(Envio envio) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
