package org.Agregador.models.dtos.input;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class HechoEstaticoDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private String fecha_hecho;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private String created_at;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private String updated_at;
    private Long fuente_id;


}
