package org.Agregador.models.dtos.input;

import lombok.Getter;
import lombok.Setter;
import org.Agregador.models.entities.SolicitudDeEliminacion.TipoEstado;
import org.Agregador.models.entities.Usuario.Usuario;

import java.util.Date;
import java.util.List;
@Getter
@Setter
public class SolicitudInputDTO {
    Long idHecho;
    String descripcion;
    String nombreUsuario;


    public SolicitudInputDTO(Long idHecho, String descripcion, String nombreUsuario) {
        this.idHecho = idHecho;
        this.descripcion = descripcion;
        this.nombreUsuario = nombreUsuario;
    }
}
