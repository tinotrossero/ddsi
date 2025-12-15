package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreacionHechoInputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private String contenidosMultimedia; // JSON textual
    private LocalDate fechaDelHecho;
}
