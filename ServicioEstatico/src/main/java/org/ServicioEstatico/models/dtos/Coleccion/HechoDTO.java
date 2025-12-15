package org.ServicioEstatico.models.dtos.Coleccion;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;


//@Data
@Getter
@Setter
public class HechoDTO {

    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private String fecha_hecho;
    private String created_at;
    private String updated_at;
    private Long fuente_id;

//    public HechoDTO(Long id, String titulo, String descripcion, String categoria, Double latitud, Double longitud, String fecha_hecho, String created_at, String updated_at, String ruta_fuente) {
//        this.id = id;
//        this.titulo = titulo;
//        this.descripcion = descripcion;
//        this.categoria = categoria;
//        this.latitud = latitud;
//        this.longitud = longitud;
//        this.fecha_hecho = fecha_hecho;
//        this.created_at = created_at;
//        this.updated_at = updated_at;
//        this.ruta_fuente = ruta_fuente;
//    }


}
