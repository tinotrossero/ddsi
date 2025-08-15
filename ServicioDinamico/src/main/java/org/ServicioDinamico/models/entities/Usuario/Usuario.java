package org.ServicioDinamico.models.entities.Usuario;

import lombok.Getter;
import lombok.Setter;
import java.util.Date;

public class Usuario {
    @Getter
    @Setter
    Long id;
    @Getter
    String nombreUsuario;
    String contrasenia;
    Date fechaDeIngreso;

}
