package org.Agregador.models.dtos.input;

import lombok.Data;

@Data
public class NombreFuenteDTO {
    private String nombre;
    private String tipo;

    public NombreFuenteDTO(String nombre, String tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }
}
