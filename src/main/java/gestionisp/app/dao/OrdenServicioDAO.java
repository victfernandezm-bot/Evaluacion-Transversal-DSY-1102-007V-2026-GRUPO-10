package gestionisp.app.dao;

import gestionisp.app.dao.entity.OrdenServicio;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface OrdenServicioDAO {
    List<OrdenServicio> listarTodas() throws SQLException;
    Optional<OrdenServicio> buscarPorCodigo(String codigo) throws SQLException;
    boolean insertar(OrdenServicio orden) throws SQLException;
    boolean actualizar(OrdenServicio orden) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
}