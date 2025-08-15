package org.Agregador.models.entities.Usuario;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
public class Contribuyente {
    private Long id;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private Usuario usuario;

    public Contribuyente(String nombre) {
        this.nombre = nombre; //Unicamente el nombre es el campo obligatorio
    }
    public Integer edad() {
        if (fechaNacimiento == null) {
            return null;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
}
