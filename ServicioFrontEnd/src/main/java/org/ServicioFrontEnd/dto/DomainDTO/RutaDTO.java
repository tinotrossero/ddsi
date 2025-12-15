package org.ServicioFrontEnd.dto.DomainDTO;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class RutaDTO {
    private String nombre;
    private String ruta;
    private MultipartFile archivo;

    public RutaDTO() {}

    public RutaDTO(String nombre, String ruta, MultipartFile archivo) {
        this.nombre = nombre;
        this.ruta = ruta;
        this.archivo = archivo;
    }
}