package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

import java.util.List;

@Data
public class HechoDTO {
    private Long idInterno;
    private Long id;
    private String coleccion;
    private String titulo;
    private String descripcion;
    private String provincia;
    private String categoria;
    private String fuente;
    private Double latitud;
    private Double longitud;
    private String fechaDelHecho;
    private String fechaDeCarga;
    private String fechaDeActualizacion;
    private Boolean procesado;
    private List<ContenidoMultimediaDTO> contenidoMultimedia;


}
