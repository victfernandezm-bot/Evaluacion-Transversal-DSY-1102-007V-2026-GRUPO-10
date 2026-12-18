package gestionisp.app.repository;

import gestionisp.app.dao.OrdenServicioDAO;
import gestionisp.app.dao.entity.OrdenServicio;
import gestionisp.app.dao.excepcion.ValidacionException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrdenServicioRepository {

    private final OrdenServicioDAO ordenServicioDAO;

    public OrdenServicioRepository(OrdenServicioDAO ordenServicioDAO) {
        this.ordenServicioDAO = ordenServicioDAO;
    }

    public List<OrdenServicio> listarTodas() throws SQLException {
        return ordenServicioDAO.listarTodas();
    }

    public Optional<OrdenServicio> buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El código de la orden no puede estar vacío.");
        }
        return ordenServicioDAO.buscarPorCodigo(codigo.trim());
    }

    public boolean guardar(OrdenServicio orden) throws SQLException {
        if (orden == null) {
            throw new ValidacionException("La orden de servicio no puede estar vacía.");
        }
        return ordenServicioDAO.insertar(orden);
    }

    public boolean actualizar(OrdenServicio orden) throws SQLException {
        if (orden == null) {
            throw new ValidacionException("La orden de servicio no puede estar vacía.");
        }
        return ordenServicioDAO.actualizar(orden);
    }

    public boolean eliminar(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe indicar el código de la orden a eliminar.");
        }
        return ordenServicioDAO.eliminar(codigo.trim());
    }
}