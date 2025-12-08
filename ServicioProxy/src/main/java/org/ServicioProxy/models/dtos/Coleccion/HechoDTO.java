package org.ServicioProxy.models.dtos.Coleccion;

import lombok.Data;


@Data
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
    private String rutaFuente;

}
