package gestionisp.app.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter  
@AllArgsConstructor 
@NoArgsConstructor 

public abstract class OrdenServicio {
    
    private int id;
    private String codigo;
    private int clienteId;
    private String estado;
    private double costoBase;
}