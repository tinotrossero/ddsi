package org.Agregador.models.dtos.output;

import lombok.Data;

@Data
public class SolicitudOutputDTO {
    Long id;
    Long idHecho;
    String tituloHecho;
    String descripcion;
    String nombreUsuario;
    Long adminId;
}
