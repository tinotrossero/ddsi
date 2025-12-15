package org.ServicioDinamico.models.dtos.output;

import lombok.Data;
import org.ServicioDinamico.models.dtos.input.ContenidoMultimediaDTO;

import java.util.List;

@Data
public class HechoOutputDTO {

    private Long id;
    private Long idUsuario;
    private String titulo;
    private String descripcion;
    private String categoria;
    // Ubicacion
    private Double latitud;
    private Double longitud;
    private String referencia;
    //
    private String fechaDelHecho;
    private String fechaDeCarga;
    private String fechaDeActualizacion;
    private List<ContenidoMultimediaDTO> cmDTO;
    private Long id_usuario;

}
