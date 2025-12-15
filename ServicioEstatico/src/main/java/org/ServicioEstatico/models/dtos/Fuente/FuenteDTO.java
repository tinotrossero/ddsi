package org.ServicioEstatico.models.dtos.Fuente;

import lombok.Data;

@Data
public class FuenteDTO {

    private Integer id;
    private String nombre;
    private String tipo;
    private String ruta;
}
