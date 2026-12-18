package gestionisp.app.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter
@AllArgsConstructor
@NoArgsConstructor 
public class CambioEquipo extends OrdenServicio {

    private String equipoActual;
    private String equipoNuevo;
    private String motivo;

    public CambioEquipo(int id, String codigo, int clienteId, String estado, double costoBase,
                        String equipoActual, String equipoNuevo, String motivo) {
        super(id, codigo, clienteId, estado, costoBase);
        this.equipoActual = equipoActual;
        this.equipoNuevo = equipoNuevo;
        this.motivo = motivo;
    }
}
