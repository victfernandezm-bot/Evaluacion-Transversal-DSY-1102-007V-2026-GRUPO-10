package gestionisp.app.dao.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter
@AllArgsConstructor 
@NoArgsConstructor 
public class InstalacionFibra extends OrdenServicio {
    private int metrosCable;
    private String equipoOnt;
    private boolean factibilidadOk;

    public InstalacionFibra(int id, String codigo, int clienteId, String estado, double costoBase, int metrosCable, String equipoOnt, boolean factibilidadOk) {
        super(id,codigo,clienteId,estado,costoBase);
        this.metrosCable = metrosCable;
        this.equipoOnt = equipoOnt;
        this.factibilidadOk = factibilidadOk;
    }
}
