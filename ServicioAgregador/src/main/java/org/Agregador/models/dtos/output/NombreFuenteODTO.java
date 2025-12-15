package org.Agregador.models.dtos.output;

import lombok.Data;

@Data
public class NombreFuenteODTO {
    String nombre;

    public NombreFuenteODTO(String nombre) {
        this.nombre = nombre;
    }
}
