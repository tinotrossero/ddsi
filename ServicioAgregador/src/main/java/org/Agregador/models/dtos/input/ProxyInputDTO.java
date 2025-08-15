package org.Agregador.models.dtos.input;

import lombok.Getter;
import lombok.Setter;
import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import java.util.List;

@Setter
@Getter
public class ProxyInputDTO {
     Long IdExterno;
    // Si cada fuente va a 'instanciar' sus propios hechos, los IDs se pueden repetir.
    // Por ende, sería conveniente que los hechos 'lleguen' al Agregador sin ID y que aquí
    // se le asigne uno de manera tal que no haya IDs repetidos.
    private String titulo;
    private String descripcion;
    private String categoria;
    private double latitud;
    private double longitud;
    private String fechaDelHecho;
    private String created_at;
    private String updated_at;
    private String fuenteId;
    //Boolean procesado;
    List<ContenidoMultimediaDTO> contenidoMultimedia;


    public ProxyInputDTO(String descripcion, String titulo, String categoria, double latitud, double longitud, String fechaDelHecho) {
        this.descripcion = descripcion;
        this.titulo = titulo;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
        //this.procesado = false;
    }

    public ProxyInputDTO(String fuenteId, String descripcion, String titulo, String categoria, double latitud, double longitud, String fechaDelHecho, String fechaDeCarga) {
        this.fuenteId = fuenteId;
        this.descripcion = descripcion;
        this.titulo = titulo;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
        this.created_at = fechaDeCarga;
    }
    public ProxyInputDTO(String descripcion, String titulo, String categoria, double latitud, double longitud, String fechaDelHecho, List<ContenidoMultimediaDTO> contenidoMultimedia ) {
        this.descripcion = descripcion;
        this.titulo = titulo;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
      //  this.procesado = false;
        this.contenidoMultimedia = contenidoMultimedia;
    }

    public ProxyInputDTO(String titulo, String descripcion, String categoria, double latitud, double longitud, String fechaDelHecho, String created_at, String updated_at) {
        this.descripcion = descripcion;
        this.titulo = titulo;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
        this.created_at = created_at;
        this.updated_at = updated_at;
      //  this.procesado = false;
    }

}

