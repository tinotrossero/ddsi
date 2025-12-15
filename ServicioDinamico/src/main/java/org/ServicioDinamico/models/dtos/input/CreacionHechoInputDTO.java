package org.ServicioDinamico.models.dtos.input;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class CreacionHechoInputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private List<ContenidoMultimediaDTO> contenidosMultimedia;
    private LocalDate fechaDelHecho;
   

}
