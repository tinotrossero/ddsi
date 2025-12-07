package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionDTO {
    private Long id;
    private List<String> hechos;
    private String titulo;
    private String descripcion;
    private List<String> criterioDePertenencia;
}
