package gestionisp.app.repository;

import gestionisp.app.dao.OrdenServicioDAO;
import gestionisp.app.dao.entity.OrdenServicio;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrdenServicioRepository {

    private final OrdenServicioDAO dao;

    public OrdenServicioRepository(OrdenServicioDAO dao) {
        this.dao = dao;
    }

    public List<OrdenServicio> listarTodas() throws SQLException {
        return dao.listarTodas();
    }

    public Optional<OrdenServicio> buscarPorCodigo(String codigo) throws SQLException {
        return dao.buscarPorCodigo(codigo);
    }

    public boolean insertar(OrdenServicio orden) throws SQLException {
        return dao.insertar(orden);
    }

    public boolean actualizar(OrdenServicio orden) throws SQLException {
        return dao.actualizar(orden);
    }

    public boolean eliminar(String codigo) throws SQLException {
        return dao.eliminar(codigo);
    }
}