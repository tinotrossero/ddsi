package org.Agregador.services;

import org.Agregador.models.dtos.input.NombreFuenteDTO;


import org.Agregador.models.dtos.output.FuenteDTO;
import org.Agregador.models.dtos.output.NombreFuenteODTO;
import org.Agregador.models.entities.Coleccion.Fuente;

import java.util.List;

public interface IFuenteService {
    void enviarFuentes(List<NombreFuenteDTO> nombres);
    void cargarFuentes(List<NombreFuenteDTO> nombres);
    void eliminarFuente(Long id);
    List<FuenteDTO>  buscar();
}
