package gestionisp.app.repository;

import gestionisp.app.dao.ClienteDAO;
import gestionisp.app.dao.entity.Cliente;
import gestionisp.app.dao.excepcion.ValidacionException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> listarTodos() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public Optional<Cliente> buscarPorRut(String rut) throws SQLException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("El RUT no puede estar vacío.");
        }
        return clienteDAO.buscarPorRut(rut.trim());
    }

    public boolean guardar(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new ValidacionException("Los datos del cliente no pueden estar vacíos.");
        }
        return clienteDAO.insertar(cliente);
    }

    public boolean actualizar(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new ValidacionException("Los datos del cliente no pueden estar vacíos.");
        }
        return clienteDAO.actualizar(cliente);
    }

    public boolean eliminar(String rut) throws SQLException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("Debe indicar el RUT del cliente a eliminar.");
        }
        return clienteDAO.eliminar(rut.trim());
    }
}