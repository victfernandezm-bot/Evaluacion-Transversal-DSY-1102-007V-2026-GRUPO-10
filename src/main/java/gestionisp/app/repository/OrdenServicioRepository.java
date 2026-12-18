package gestionisp.app.repository;

import gestionisp.app.dao.OrdenServicioDAO;
import gestionisp.app.dao.entity.OrdenServicio;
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
        return ordenServicioDAO.buscarPorCodigo(codigo);
    }

    public boolean guardar(OrdenServicio orden) throws SQLException {
        return ordenServicioDAO.insertar(orden);
    }

    public boolean actualizar(OrdenServicio orden) throws SQLException {
        return ordenServicioDAO.actualizar(orden);
    }

    public boolean eliminar(String codigo) throws SQLException {
        return ordenServicioDAO.eliminar(codigo);
    }
}