package org.Agregador.models.dtos.output;

import lombok.Data;
import org.Agregador.models.dtos.ContenidoMultimediaDTO;

import java.util.List;


@Data
public class HechoOutputDTO {

    private Long idInterno;
    private String coleccion;
    private String titulo;
    private String descripcion;
    private String provincia;
    private String fuente;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private String fechaDelHecho;
    private String fechaDeCarga;
    private String fechaDeActualizacion;
    private List<ContenidoMultimediaDTO> cmDTO;

//    public HechoOutputDTO(Long id, String titulo, String descripcion, String categoria, Double latitud, Double longitud, String fechaDelHecho, String fechaDeCarga, String fechaActualizacion, List<ContenidoMultimediaDTO> cmDTO) {
//        this.idInterno= id;
//        this.titulo = titulo;
//        this.descripcion = descripcion;
//        this.categoria = categoria;
//        this.latitud = latitud;
//        this.longitud = longitud;
//        this.fechaDelHecho = fechaDelHecho;
//        this.fechaDeCarga = fechaDeCarga;
//        this.cmDTO = cmDTO;
//        this.fechaDeActualizacion = fechaActualizacion;
//    }
}
