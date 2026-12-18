package gestionisp.app.dao.entity;

<<<<<<< HEAD
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter
@AllArgsConstructor
@NoArgsConstructor 
=======
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
>>>>>>> ded60ba (Se hicieron modificaciones generales al proyecto)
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
