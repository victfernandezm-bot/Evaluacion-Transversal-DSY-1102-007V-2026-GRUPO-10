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

    private final OrdenServicioRepository ordenRepository;

    public OrdenServicioService(OrdenServicioRepository ordenRepository) {
        this.ordenRepository = ordenRepository;
    }

    public List<OrdenServicio> listarOrdenes() throws SQLException {
        return ordenRepository.listarTodas();
    }

    public Optional<OrdenServicio> buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El código de la orden no puede estar vacío.");
        }
        return ordenRepository.buscarPorCodigo(codigo.trim().toUpperCase());
    }

    public boolean registrarOrden(OrdenServicio orden) throws SQLException {
        validarOrden(orden);
        if (orden.getEstado() == null || orden.getEstado().isBlank()) {
            orden.setEstado("PENDIENTE");
        }
        return ordenRepository.guardar(orden);
    }

    public boolean actualizarOrden(OrdenServicio orden) throws SQLException {
        validarOrden(orden);
        Optional<OrdenServicio> actual = ordenRepository.buscarPorCodigo(orden.getCodigo().trim().toUpperCase());
        if (actual.isPresent() && "COMPLETADA".equalsIgnoreCase(actual.get().getEstado())) {
            throw new ValidacionException("No se puede modificar una orden que ya está COMPLETADA.");
        }
        return ordenRepository.actualizar(orden);
    }

    public boolean eliminarOrden(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe indicar el código de la orden a eliminar.");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        Optional<OrdenServicio> actual = ordenRepository.buscarPorCodigo(codigoNormalizado);
        if (actual.isPresent() && "COMPLETADA".equalsIgnoreCase(actual.get().getEstado())) {
            throw new ValidacionException("No se puede eliminar una orden que ya está COMPLETADA.");
        }
        return ordenRepository.eliminar(codigoNormalizado);
    }

    public double calcularCostoTotal(OrdenServicio orden) {
        validarOrden(orden);
        double base = orden.getCostoBase();

        if (orden instanceof InstalacionFibra) {
            InstalacionFibra f = (InstalacionFibra) orden;
            double extraMetros = f.getMetrosCable() > 100 ? (f.getMetrosCable() - 100) * 150.0 : 0.0;
            double recargoFactibilidad = f.isFactibilidadOk() ? 0.0 : 5000.0;
            return base + extraMetros + recargoFactibilidad;
        }
        if (orden instanceof SoporteTecnico) {
            SoporteTecnico s = (SoporteTecnico) orden;
            double recargoVisita = s.isVisitaDomicilio() ? 6000.0 : 0.0;
            return base + recargoVisita;
        }
        if (orden instanceof CambioEquipo) {
            return base + 3500.0;
        }
        return base;
    }

    private void validarOrden(OrdenServicio orden) {
        if (orden == null) {
            throw new ValidacionException("La orden de servicio no puede ser nula.");
        }
        if (orden.getCodigo() == null || !orden.getCodigo().trim().matches("ORD-\\d{3,6}")) {
            throw new ValidacionException("El código debe tener el formato ORD-001.");
        }
        if (orden.getClienteId() <= 0) {
            throw new ValidacionException("Debe seleccionar un cliente válido.");
        }
        if (orden.getCostoBase() < 0) {
            throw new ValidacionException("El costo base no puede ser negativo.");
        }

        if (orden instanceof InstalacionFibra) {
            InstalacionFibra f = (InstalacionFibra) orden;
            if (f.getMetrosCable() < 0 || f.getMetrosCable() > 2000) {
                throw new ValidacionException("Los metros de cable deben estar entre 0 y 2000.");
            }
            if (f.getEquipoOnt() == null || f.getEquipoOnt().isBlank()) {
                throw new ValidacionException("Debe indicar el equipo ONT.");
            }
        } else if (orden instanceof SoporteTecnico) {
            SoporteTecnico s = (SoporteTecnico) orden;
            if (s.getDiagnostico() == null || s.getDiagnostico().isBlank()) {
                throw new ValidacionException("Debe indicar el diagnóstico del soporte técnico.");
            }
        } else if (orden instanceof CambioEquipo) {
            CambioEquipo c = (CambioEquipo) orden;
            if (c.getEquipoActual() == null || c.getEquipoActual().isBlank()
                    || c.getEquipoNuevo() == null || c.getEquipoNuevo().isBlank()) {
                throw new ValidacionException("Debe indicar el equipo actual y el equipo nuevo.");
            }
        }
    }
}