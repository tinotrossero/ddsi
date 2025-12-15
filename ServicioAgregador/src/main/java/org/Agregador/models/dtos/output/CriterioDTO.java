package org.Agregador.models.dtos.output;

import lombok.Data;

@Data
public class CriterioDTO {
    Long id;
    String titulo;
    String fecha_inicial;
    String fecha_final;
    String referencia_ubicacion;
    String tipo_categoria;
    String descripcion;
}
