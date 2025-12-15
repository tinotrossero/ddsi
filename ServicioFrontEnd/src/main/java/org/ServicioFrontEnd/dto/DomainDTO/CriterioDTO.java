package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

@Data
public class CriterioDTO {
    String id;
    String titulo;
    String fecha_inicial;
    String fecha_final;
    String referencia_ubicacion;
    String tipo_categoria;
    String descripcion;
}
