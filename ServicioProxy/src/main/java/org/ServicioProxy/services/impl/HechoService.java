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
    public List<HechoDTO> FiltrarPorParamsPaginados(QueryParamsHechoInputDTO params,
                                                    Integer page,
                                                    Integer size) {

        // Traigo TODOS los hechos cargados en el proxy
        List<Hecho> hechos = fuenteService.buscarHechos();

        // Aplico filtros (categoria, fechas, fuente, etc.)
        List<Hecho> filtrados = getHechosFiltrados(params, hechos, normalizador);

        // Paginación manual (0-based)
        int fromIndex = Math.min(page * size, filtrados.size());
        int toIndex   = Math.min(fromIndex + size, filtrados.size());

        if (fromIndex >= toIndex) {
            return List.of();
        }

        return filtrados.subList(fromIndex, toIndex)
                .stream()
                .map(this::hechoToDTO)
                .toList();
    }

    // Ahora este método devuelve List<Hecho>, no DTO
    List<Hecho> getHechosFiltrados(QueryParamsHechoInputDTO paramsHechoInputDTO,
                                   List<Hecho> hechos,
                                   NormalizadorStrings normalizador) {

        // CATEGORIA
        if (paramsHechoInputDTO.getCategoria() != null) {
            String categoriaFiltro = normalizador.normalizar(paramsHechoInputDTO.getCategoria());
            hechos = hechos.stream()
                    .filter(hecho -> hecho.getCategoria() != null
                            && hecho.getCategoria().getTipo() != null
                            && normalizador.normalizar(hecho.getCategoria().getTipo())
                            .equals(categoriaFiltro))
                    .toList();
        }

        // FECHA REPORTE DESDE
        if (paramsHechoInputDTO.getFecha_reporte_desde() != null) {
            LocalDateTime fechaReporteDesde =
                    LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_desde());
            hechos = hechos.stream()
                    .filter(hecho -> hecho.getFechaDeCarga() != null
                            && !hecho.getFechaDeCarga().isBefore(fechaReporteDesde)) // >=
                    .toList();
        }

        // FECHA REPORTE HASTA
        if (paramsHechoInputDTO.getFecha_reporte_hasta() != null) {
            LocalDateTime fechaReporteHasta =
                    LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_hasta());
            hechos = hechos.stream()
                    .filter(hecho -> hecho.getFechaDeCarga() != null
                            && !hecho.getFechaDeCarga().isAfter(fechaReporteHasta)) // <=
                    .toList();
        }

        // FECHA ACONTECIMIENTO DESDE
        if (paramsHechoInputDTO.getFecha_acontecimiento_desde() != null) {
            LocalDateTime fechaAcontecimientoDesde =
                    LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_desde());
            hechos = hechos.stream()
                    .filter(hecho -> hecho.getFechaDelHecho() != null
                            && !hecho.getFechaDelHecho().isBefore(fechaAcontecimientoDesde))
                    .toList();
        }

        // FECHA ACONTECIMIENTO HASTA
        if (paramsHechoInputDTO.getFecha_acontecimiento_hasta() != null) {
            LocalDateTime fechaAcontecimientoHasta =
                    LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_hasta());
            hechos = hechos.stream()
                    .filter(hecho -> hecho.getFechaDelHecho() != null
                            && !hecho.getFechaDelHecho().isAfter(fechaAcontecimientoHasta))
                    .toList();
        }

        // FUENTE: por nombre (si params.fuente viene con el nombre)
        if (paramsHechoInputDTO.getFuente() != null) {
            String fuenteFiltro = normalizador.normalizar(paramsHechoInputDTO.getFuente());
            hechos = hechos.stream()
                    .filter(hecho -> hecho.getFuente() != null
                            && hecho.getFuente().getNombre() != null
                            && normalizador.normalizar(hecho.getFuente().getNombre())
                            .equals(fuenteFiltro))
                    .toList();
        }

        // Provincia: ver punto 2.2 -> hoy no se puede filtrar acá

        return hechos;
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
        hechoDTO.setRutaFuente(hecho.getFuente().getRuta());
        return hechoDTO;
    }
}
