package org.GestoDeUsuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroUsuarioDTO {
    private String nombre;
    private String apellido;
    private String fechaNacimiento;
    private String username;
    private String password;
    private String role; // "ADMIN" o "CONTRIBUYENTE". Default : CONTRIBUYENTE
}