package org.Agregador.models.dtos.input;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class HechoInputDTO {
    String IdExterno;
    String titulo;
    String descripcion;
    String categoria;
    double latitud;
    double longitud;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    LocalDateTime fechaDelHecho;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    LocalDateTime fechaDeCarga;
    String rutaFuente;
    String fuenteId;
    List<ContenidoMultimediaDTO> contenidoMultimedia;


    public HechoInputDTO(String idExterno, String descripcion, String titulo, String categoria, double latitud, double longitud, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga) {
        this.IdExterno = idExterno;
        this.descripcion = descripcion;
        this.titulo = titulo;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = fechaDeCarga;
    }
    public HechoInputDTO(String idExterno, String descripcion, String titulo, String categoria, double latitud, double longitud, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, List<ContenidoMultimediaDTO> contenidoMultimedia ) {
        this.IdExterno = idExterno;
        this.descripcion = descripcion;
        this.titulo = titulo;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = fechaDeCarga;
        this.contenidoMultimedia = contenidoMultimedia;
    }

}

