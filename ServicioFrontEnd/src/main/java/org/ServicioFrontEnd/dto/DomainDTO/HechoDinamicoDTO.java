package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class HechoDinamicoDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private List<ContenidoMultimediaDTO> contenidosMultimedia;
    private LocalDate fechaDelHecho;
    private Long idUsuario;
}
