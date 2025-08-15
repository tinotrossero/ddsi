package org.Agregador.models.entities.Usuario;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Administrador {
    private Long id;
    private String nombreCompleto;
    private Usuario usuario;

    public Administrador(String nombreCompleto, Usuario usuario) {
        this.nombreCompleto = nombreCompleto;
        this.usuario = usuario;
    }

}
