package org.GestoDeUsuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.GestoDeUsuarios.models.entities.Permiso;
import org.GestoDeUsuarios.models.entities.Rol;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRolesPermissionsDTO {
    private String username;
    private String rol;
    private List<String> permisos;
}