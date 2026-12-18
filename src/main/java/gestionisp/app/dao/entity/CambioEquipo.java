package gestionisp.app.dao.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CambioEquipo extends OrdenServicio {
    private String equipoActual;
    private String equipoNuevo;
    private String motivo;

    @Override
    public String getTipoNombre() {
        return "CAMBIO_EQUIPO";
    }

    @Override
    public double calcularCostoTotal() {
        return getCostoBase() + 5000;
    }
}
