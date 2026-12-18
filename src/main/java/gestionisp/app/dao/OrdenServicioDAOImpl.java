package gestionisp.app.dao;

import gestionisp.app.dao.entity.CambioEquipo;
import gestionisp.app.dao.entity.InstalacionFibra;
import gestionisp.app.dao.entity.OrdenServicio;
import gestionisp.app.dao.entity.SoporteTecnico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenServicioDAOImpl implements OrdenServicioDAO {

    @Override
    public List<OrdenServicio> listarTodas() throws SQLException {
        List<OrdenServicio> ordenes = new ArrayList<>();
        String sql = "SELECT id, codigo, cliente_id, tipo_orden, estado, costo_base, " +
                     "metros_cable, equipo_ont, factibilidad_ok, " +
                     "diagnostico, prioridad, visita_domicilio, " +
                     "equipo_actual, equipo_nuevo, motivo " +
                     "FROM ordenes_servicio ORDER BY id";

        Connection conn = ConnectionDataBase.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
        }
        return ordenes;
    }

    @Override
    public Optional<OrdenServicio> buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, cliente_id, tipo_orden, estado, costo_base, " +
                     "metros_cable, equipo_ont, factibilidad_ok, " +
                     "diagnostico, prioridad, visita_domicilio, " +
                     "equipo_actual, equipo_nuevo, motivo " +
                     "FROM ordenes_servicio WHERE codigo = ?";

        Connection conn = ConnectionDataBase.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean insertar(OrdenServicio orden) throws SQLException {
        String sql = "INSERT INTO ordenes_servicio (" +
                     "codigo, cliente_id, tipo_orden, estado, costo_base, " +
                     "metros_cable, equipo_ont, factibilidad_ok, " +
                     "diagnostico, prioridad, visita_domicilio, " +
                     "equipo_actual, equipo_nuevo, motivo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = ConnectionDataBase.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orden.getCodigo());
            ps.setInt(2, orden.getClienteId());
            ps.setString(3, resolverTipo(orden));
            ps.setString(4, orden.getEstado());
            ps.setDouble(5, orden.getCostoBase());
            rellenarCamposSubtipoInsert(ps, orden);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(OrdenServicio orden) throws SQLException {
        String sql = "UPDATE ordenes_servicio SET cliente_id = ?, estado = ?, costo_base = ?, " +
                     "metros_cable = ?, equipo_ont = ?, factibilidad_ok = ?, " +
                     "diagnostico = ?, prioridad = ?, visita_domicilio = ?, " +
                     "equipo_actual = ?, equipo_nuevo = ?, motivo = ? " +
                     "WHERE codigo = ?";

        Connection conn = ConnectionDataBase.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orden.getClienteId());
            ps.setString(2, orden.getEstado());
            ps.setDouble(3, orden.getCostoBase());
            rellenarCamposSubtipoUpdate(ps, orden);
            ps.setString(13, orden.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM ordenes_servicio WHERE codigo = ?";

        Connection conn = ConnectionDataBase.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    private String resolverTipo(OrdenServicio orden) {
        if (orden instanceof InstalacionFibra) {
            return "INSTALACION_FIBRA";
        }
        if (orden instanceof SoporteTecnico) {
            return "SOPORTE_TECNICO";
        }
        if (orden instanceof CambioEquipo) {
            return "CAMBIO_EQUIPO";
        }
        return "GENERAL";
    }

    private void rellenarCamposSubtipoInsert(PreparedStatement ps, OrdenServicio orden) throws SQLException {
        ps.setNull(6, Types.NUMERIC);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.NUMERIC);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.NUMERIC);
        ps.setNull(12, Types.VARCHAR);
        ps.setNull(13, Types.VARCHAR);
        ps.setNull(14, Types.VARCHAR);

        if (orden instanceof InstalacionFibra) {
            InstalacionFibra f = (InstalacionFibra) orden;
            ps.setInt(6, f.getMetrosCable());
            ps.setString(7, f.getEquipoOnt());
            ps.setInt(8, f.isFactibilidadOk() ? 1 : 0);
        } else if (orden instanceof SoporteTecnico) {
            SoporteTecnico s = (SoporteTecnico) orden;
            ps.setString(9, s.getDiagnostico());
            ps.setString(10, s.getPrioridad());
            ps.setInt(11, s.isVisitaDomicilio() ? 1 : 0);
        } else if (orden instanceof CambioEquipo) {
            CambioEquipo c = (CambioEquipo) orden;
            ps.setString(12, c.getEquipoActual());
            ps.setString(13, c.getEquipoNuevo());
            ps.setString(14, c.getMotivo());
        }
    }

    private void rellenarCamposSubtipoUpdate(PreparedStatement ps, OrdenServicio orden) throws SQLException {
        ps.setNull(4, Types.NUMERIC);
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.NUMERIC);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.NUMERIC);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.VARCHAR);
        ps.setNull(12, Types.VARCHAR);

        if (orden instanceof InstalacionFibra) {
            InstalacionFibra f = (InstalacionFibra) orden;
            ps.setInt(4, f.getMetrosCable());
            ps.setString(5, f.getEquipoOnt());
            ps.setInt(6, f.isFactibilidadOk() ? 1 : 0);
        } else if (orden instanceof SoporteTecnico) {
            SoporteTecnico s = (SoporteTecnico) orden;
            ps.setString(7, s.getDiagnostico());
            ps.setString(8, s.getPrioridad());
            ps.setInt(9, s.isVisitaDomicilio() ? 1 : 0);
        } else if (orden instanceof CambioEquipo) {
            CambioEquipo c = (CambioEquipo) orden;
            ps.setString(10, c.getEquipoActual());
            ps.setString(11, c.getEquipoNuevo());
            ps.setString(12, c.getMotivo());
        }
    }

    private OrdenServicio mapearOrden(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo_orden");
        OrdenServicio orden;

        if ("INSTALACION_FIBRA".equalsIgnoreCase(tipo)) {
            InstalacionFibra f = new InstalacionFibra();
            f.setMetrosCable(rs.getInt("metros_cable"));
            f.setEquipoOnt(rs.getString("equipo_ont"));
            f.setFactibilidadOk(rs.getInt("factibilidad_ok") == 1);
            orden = f;
        } else if ("SOPORTE_TECNICO".equalsIgnoreCase(tipo)) {
            SoporteTecnico s = new SoporteTecnico();
            s.setDiagnostico(rs.getString("diagnostico"));
            s.setPrioridad(rs.getString("prioridad"));
            s.setVisitaDomicilio(rs.getInt("visita_domicilio") == 1);
            orden = s;
        } else if ("CAMBIO_EQUIPO".equalsIgnoreCase(tipo)) {
            CambioEquipo c = new CambioEquipo();
            c.setEquipoActual(rs.getString("equipo_actual"));
            c.setEquipoNuevo(rs.getString("equipo_nuevo"));
            c.setMotivo(rs.getString("motivo"));
            orden = c;
        } else {
            orden = new InstalacionFibra();
        }

        orden.setId(rs.getInt("id"));
        orden.setCodigo(rs.getString("codigo"));
        orden.setClienteId(rs.getInt("cliente_id"));
        orden.setEstado(rs.getString("estado"));
        orden.setCostoBase(rs.getDouble("costo_base"));

        return orden;
    }
}