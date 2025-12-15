package org.ServicioEstadisticas.services;

import org.ServicioEstadisticas.models.dtos.input.HechoInputDTO;

import java.util.List;

public interface IHechoService {
    void procesar_hechos();
    void generar_hechos(List<HechoInputDTO> hechos);

}
