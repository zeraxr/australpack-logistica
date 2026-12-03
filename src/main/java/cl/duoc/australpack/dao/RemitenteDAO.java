package cl.duoc.australpack.dao;

import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.model.Remitente;
import java.util.List;

public interface RemitenteDAO {

    List<Remitente> obtenerTodos() throws PersistenciaException;

    Remitente buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Remitente remitente) throws PersistenciaException;

    void actualizar(Remitente remitente) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
