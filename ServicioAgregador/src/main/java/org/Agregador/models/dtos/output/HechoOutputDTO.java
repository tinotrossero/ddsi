package org.Agregador.models.dtos.output;

import lombok.Data;


@Data
public class HechoOutputDTO {

    private String id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private String latitud;
    private String longitud;
    private String fechaDelHecho;
    private String fechaDeCarga;

    public HechoOutputDTO(String id, String titulo, String descripcion, String categoria, String latitud, String longitud, String fechaDelHecho, String fechaDeCarga) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = fechaDeCarga;
    }
}
