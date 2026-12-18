package gestionisp.app.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Data;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Data
public abstract class OrdenServicio implements Calculable {
    
    private int id;
    private String codigo;
    private int clienteId;
    private String estado;
    private double costoBase;

    public abstract String getTipoNombre();

    @Override
    public double calcularCostoTotal() {
        return costoBase;
    }
}