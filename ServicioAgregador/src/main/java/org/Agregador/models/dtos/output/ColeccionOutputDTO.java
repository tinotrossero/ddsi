package org.Agregador.models.dtos.output;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionOutputDTO {
    private String id;
    private List<String> hechos; //LISTA DE TITULOS, SACAR DE NO SER NECESARIO
    private String titulo;
    private String descripcion;
    //private String fuente;
    private String criterioDePertenencia;

    public ColeccionOutputDTO(String id,List<String> hechos, String titulo, String descripcion, String criterioDePertenencia) {
        this.id = id;
        this.hechos = hechos;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterioDePertenencia;
    }
    
    // TODO Cuando el usuario pida ver una coleccion NO DEBE SER
    // TODO MOSTRADAS las fuentes pero si cuando lo pide el ADMIN.
    // TODO HACER OTRO DTO Y ACOMODAR EL FLUJO.
    
}
