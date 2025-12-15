package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class SolicitudEliminacionDTO {
    Long id;
    Long idHecho;
    String tituloHecho;
    String descripcion;
    String nombreUsuario;

}
