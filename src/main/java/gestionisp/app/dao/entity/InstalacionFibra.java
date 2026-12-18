package gestionisp.app.dao.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InstalacionFibra extends OrdenServicio {
    private int metrosCable;
    private String equipoOnt;
    private boolean factibilidadOk;

    @Override
    public String getTipoNombre() {
        return "INSTALACION_FIBRA";
    }

    @Override
    public double calcularCostoTotal() {
        double extraMetros = Math.max(0, metrosCable - 50) * 500;
        return getCostoBase() + extraMetros;
    }
}