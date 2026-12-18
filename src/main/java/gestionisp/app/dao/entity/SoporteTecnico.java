package gestionisp.app.dao.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SoporteTecnico extends OrdenServicio {
    private String diagnostico;
    private String prioridad;
    private boolean visitaDomicilio;

    @Override
    public String getTipoNombre() {
        return "SOPORTE_TECNICO";
    }

    @Override
    public double calcularCostoTotal() {
        double recargoVisita = visitaDomicilio ? 12000 : 0;
        double recargoPrioridad = "ALTA".equalsIgnoreCase(prioridad) ? 8000 : 0;
        return getCostoBase() + recargoVisita + recargoPrioridad;
    }
}