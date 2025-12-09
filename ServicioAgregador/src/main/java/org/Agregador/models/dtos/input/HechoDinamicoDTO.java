package org.Agregador.models.dtos.input;

import lombok.Data;
import org.Agregador.models.dtos.ContenidoMultimediaDTO;

import java.util.List;

@Data
public class HechoDinamicoDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private String referencia;
    private String fechaDelHecho;
    private String fechaDeCarga;
    private String fechaDeActualizacion;
    private List<ContenidoMultimediaDTO> cmDTO;
    private Long id_usuario;

}
