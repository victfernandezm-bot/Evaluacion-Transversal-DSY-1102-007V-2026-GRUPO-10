package gestionisp.app.service;

import gestionisp.app.dao.entity.CambioEquipo;
import gestionisp.app.dao.entity.InstalacionFibra;
import gestionisp.app.dao.entity.OrdenServicio;
import gestionisp.app.dao.entity.SoporteTecnico;
import gestionisp.app.dao.excepcion.ValidacionException;
import gestionisp.app.repository.OrdenServicioRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrdenServicioService {

    private final OrdenServicioRepository repository;

    public OrdenServicioService(OrdenServicioRepository repository) {
        this.repository = repository;
    }

    public List<OrdenServicio> listarTodas() throws SQLException {
        return repository.listarTodas();
    }

    public void registrarOrden(OrdenServicio orden) throws SQLException, ValidacionException {
        validarOrden(orden);
        Optional<OrdenServicio> existente = repository.buscarPorCodigo(orden.getCodigo());
        if (existente.isPresent()) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo());
        }
        orden.setEstado("PENDIENTE");
        repository.insertar(orden);
    }

    public void actualizarOrden(OrdenServicio orden) throws SQLException, ValidacionException {
        validarOrden(orden);
        repository.actualizar(orden);
    }

    public void eliminarOrden(String codigo) throws SQLException, ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe indicar el código de la orden a eliminar.");
        }
        repository.eliminar(codigo);
    }

    private void validarOrden(OrdenServicio orden) throws ValidacionException {
        if (orden == null) {
            throw new ValidacionException("La orden no puede ser nula.");
        }
        if (orden.getCodigo() == null || !orden.getCodigo().matches("ORD-[0-9]{4,}")) {
            throw new ValidacionException("El código debe tener formato ORD-1001.");
        }
        if (orden.getClienteId() <= 0) {
            throw new ValidacionException("El ID de cliente debe ser mayor que 0.");
        }
        if (orden.getCostoBase() < 0) {
            throw new ValidacionException("El costo base no puede ser negativo.");
        }
        if (orden instanceof InstalacionFibra f) {
            if (f.getMetrosCable() < 0) {
                throw new ValidacionException("Los metros de cable no pueden ser negativos.");
            }
            if (f.getEquipoOnt() == null || f.getEquipoOnt().isBlank()) {
                throw new ValidacionException("Debe ingresar el modelo de ONT.");
            }
        } else if (orden instanceof SoporteTecnico s) {
            if (s.getDiagnostico() == null || s.getDiagnostico().isBlank()) {
                throw new ValidacionException("Debe ingresar el diagnóstico.");
            }
        } else if (orden instanceof CambioEquipo c) {
            if (c.getEquipoActual() == null || c.getEquipoActual().isBlank()
                    || c.getEquipoNuevo() == null || c.getEquipoNuevo().isBlank()) {
                throw new ValidacionException("Debe indicar equipo actual y equipo nuevo.");
            }
        }
    }
}