package org.ServicioFrontEnd.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroInputDTO {
    private String nombre;
    private String apellido;
    private String fechaNacimiento;
    private String username;
    private String password;
    private String confirmPassword;
}