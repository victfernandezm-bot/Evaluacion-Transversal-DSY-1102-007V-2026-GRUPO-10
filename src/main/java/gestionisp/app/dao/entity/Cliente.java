package gestionisp.app.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class Cliente {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;
    private String direccion;
    private String plan;


}
    
