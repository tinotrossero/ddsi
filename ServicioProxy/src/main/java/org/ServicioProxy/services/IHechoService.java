package org.ServicioProxy.services;

import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import org.ServicioProxy.models.dtos.Coleccion.QueryParamsHechoInputDTO;

import java.util.List;

public interface IHechoService {
    List<HechoDTO> FiltrarPorParamsPaginados(QueryParamsHechoInputDTO params, Integer page, Integer size);
}
