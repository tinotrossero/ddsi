package org.ServicioProxy.services.impl;

import org.ServicioProxy.helpers.NormalizadorStrings;
import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import org.ServicioProxy.models.dtos.Coleccion.QueryParamsHechoInputDTO;
import org.ServicioProxy.models.entities.Coleccion.Hecho;
import org.ServicioProxy.services.IFuenteService;
import org.ServicioProxy.services.IHechoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HechoService implements IHechoService {

    private final IFuenteService fuenteService;
    private final NormalizadorStrings normalizador;

    public HechoService(IFuenteService fuenteService, NormalizadorStrings normalizadorStrings) {
        this.fuenteService = fuenteService;
        this.normalizador = normalizadorStrings;
    }

    @Override
    public List<HechoDTO> FiltrarPorParamsPaginados(QueryParamsHechoInputDTO params, Integer page, Integer size) {
        List<Hecho> hechosDTO = fuenteService.buscarHechos();

        return getHechosFiltrados(params, hechosDTO, normalizador);
    }

    List<HechoDTO> getHechosFiltrados(QueryParamsHechoInputDTO paramsHechoInputDTO, List<Hecho> hechos, NormalizadorStrings normalizador) {
        if(paramsHechoInputDTO.getCategoria() != null){
            //NORMALIZO LA CATEGORIA DE FILTRO
            String categoriaFiltro = normalizador.normalizar(paramsHechoInputDTO.getCategoria());
            //FILTRO
            hechos = hechos.stream().filter(hecho ->  normalizador.normalizar(hecho.getCategoria().getTipo()).equals(categoriaFiltro)).toList();
        }
        if (paramsHechoInputDTO.getFecha_reporte_desde() != null) {
            //CONVERTIR STRING A FECHA
            LocalDateTime fechaReporteDesde = LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_desde());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDeCarga().isAfter(fechaReporteDesde)).toList();
        }
        if (paramsHechoInputDTO.getFecha_reporte_hasta() != null){
            LocalDateTime fechaReporteHasta = LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_hasta());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDeCarga().isBefore(fechaReporteHasta)).toList();
        }
        if (paramsHechoInputDTO.getFecha_acontecimiento_desde()!= null){
            LocalDateTime fechaAcontecimientoDesde = LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_desde());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isAfter(fechaAcontecimientoDesde)).toList();
        }
        if (paramsHechoInputDTO.getFecha_acontecimiento_hasta()!= null){
            LocalDateTime fechaAcontecimientoHasta = LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_hasta());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isBefore(fechaAcontecimientoHasta)).toList();
        }
        return hechos.stream().map(this::hechoToDTO).toList();
    }


    private HechoDTO hechoToDTO(Hecho hecho) {
        var hechoDTO = new HechoDTO();
        hechoDTO.setId(hecho.getId());
        hechoDTO.setCategoria(hecho.getCategoria().getTipo());
        hechoDTO.setFecha_hecho(hecho.getFechaDelHecho().toString());
        hechoDTO.setDescripcion(hecho.getDescripcion());
        hechoDTO.setLatitud(hecho.getUbicacion().getLatitud());
        hechoDTO.setLongitud(hecho.getUbicacion().getLongitud());
        hechoDTO.setTitulo(hecho.getTitulo());
        hechoDTO.setCreated_at(hecho.getFechaDeCarga().toString());
        hechoDTO.setUpdated_at(hecho.getFechaActualizacion().toString());
        return hechoDTO;
    }
}
