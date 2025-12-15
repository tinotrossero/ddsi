package org.Agregador.models.dtos.output;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionHechosDTO {
    private Long id;
    private List<HechoOutputDTO> hechos;
    private String titulo;
    private String descripcion;
    private String criterioDePertenencia;

    public ColeccionHechosDTO(Long id, List<HechoOutputDTO> hechos, String titulo, String descripcion, String criterioDePertenencia) {
        this.id = id;
        this.hechos = hechos;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterioDePertenencia;
    }

}
