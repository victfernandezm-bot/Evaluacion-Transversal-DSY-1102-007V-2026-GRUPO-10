package gestionisp.app.dao;

import gestionisp.app.dao.entity.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    List<Cliente> listarTodos() throws SQLException;
    Optional<Cliente> buscarPorRut(String rut) throws SQLException;
    boolean insertar(Cliente cliente) throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(String rut) throws SQLException;
}