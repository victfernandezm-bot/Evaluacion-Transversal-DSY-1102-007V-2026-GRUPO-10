package gestionisp.app.dao.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SoporteTecnico extends OrdenServicio {
    private String diagnostico;
    private String prioridad;
    private boolean visitaDomicilio;

    public SoporteTecnico(int id, String codigo, int clienteId, String estado, double costoBase, String diagnostico, String prioridad, boolean visitaDomicilio) {
        super(id,codigo,clienteId,estado,costoBase);
        this.diagnostico = diagnostico;
        this.prioridad = prioridad;
        this.visitaDomicilio = visitaDomicilio;
    }
    
}
