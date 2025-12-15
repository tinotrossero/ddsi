package org.Agregador.services;

import org.Agregador.models.dtos.output.HechoOutputDTO;

import java.util.List;

public interface IAServiceEstadisticas {
    List<HechoOutputDTO> obtenerTodosLosHechos();
}
