package org.Agregador.services;



import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.List;

public interface IHechoService {

    //public List<HechoOutputDTO> FiltrarPorParametros(QueryParamsHechoInputDTO paramsHechoInputDTO, int page, int size);
    public PageResponse<HechoOutputDTO> FiltrarPorParamsPaginados(QueryParamsHechoInputDTO paramsHechoInputDTO, Integer page, Integer size);

    public HechoOutputDTO mostrarHecho(Long id);
    public List<HechoOutputDTO> obtenerTop3HechosMasPedidos();
}