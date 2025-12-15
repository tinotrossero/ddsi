package org.Agregador.services;


import org.Agregador.models.dtos.input.ColeccionInputDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.CategoriaDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.CriteriosPertenencia.CriterioPertenencia;

import java.util.List;

public interface IColeccionService {
     void crearColeccion(ColeccionInputDTO coleccionInputDTO);
     List<ColeccionOutputDTO> devuelveColeccionesDisponibles();
//     List<HechoOutputDTO> filtrarHechosDeColeccion(Long idColeccion, QueryParamsHechoInputDTO paramsHechoInputDTO);
//     List<HechoOutputDTO> navegacionCurada(Long id, QueryParamsHechoInputDTO paramsHechoInputDTO );
     PageResponse<HechoOutputDTO> filtrarHechosDeColeccionPaginados(Long idColeccion, QueryParamsHechoInputDTO paramsHechoInputDTO, Integer page, Integer size);
     PageResponse<HechoOutputDTO> navegacionCuradaPaginada(Long idColeccion, QueryParamsHechoInputDTO paramsHechoInputDTO, Integer page, Integer size);
     Boolean cambiarConsenso(String idColeccion,String nuevoConsenso);
     void eliminarColeccion(Long id);
     void actualizarColeccion(ColeccionInputDTO coleccionInputDTO);
     void agregarFuente(Long idCole, Long idInterno);
     void eliminarFuente(Long idCole, Long idInterno);
     ColeccionOutputDTO obtenerColeccion(Long id);
     ColeccionOutputDTO obtenerColeccionConMasHechos();
     List<CriterioPertenencia> obtenerCriteriosDePertenencia();
     List<CategoriaDTO> obtenerTodasLasCategorias();

}
