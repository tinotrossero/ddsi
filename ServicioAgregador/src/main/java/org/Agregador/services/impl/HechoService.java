package org.Agregador.services.impl;


import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.Coleccion.Categoria;
import org.Agregador.models.entities.Coleccion.ContenidoMultimedia;
import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.entities.Coleccion.Hecho;

import org.Agregador.models.entities.Coleccion.Ubicacion;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.services.IHechoService;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class HechoService implements IHechoService {

    private final IHechoRepository hechoRepository;
    public NormalizadorStrings normalizador;

    public AServiceProxy serviceProxy;

    public HechoService(IHechoRepository hechoRepository, AServiceProxy serviceProxy, NormalizadorStrings normalizador){
        this.hechoRepository = hechoRepository;
        this.serviceProxy = serviceProxy;
        this.normalizador = normalizador;
    }

//    public PageResponse<HechoOutputDTO> FiltrarPorParamsPaginados(QueryParamsHechoInputDTO params, Integer page, Integer size){
//        Pageable pageable = PageRequest.of(page, size/2);
//        Long total;
//
//        Page<Hecho> hechosPage = hechoRepository.filtrarPorParametros(
//                params.getCategoria(),
//                params.getFecha_reporte_desde(),
//                params.getFecha_reporte_hasta(),
//                params.getFecha_acontecimiento_desde(),
//                params.getFecha_acontecimiento_hasta(),
//                params.getProvincia(),
//                pageable
//        );
//
//        PageResponse<Hecho> hechosProxyPage = serviceProxy.obtenerHechosProxy(params, page, size/2)
//                .filter(Objects::nonNull)
//                .block();
//
//
//        List<HechoOutputDTO> hechosDTO = hechosPage.getContent().stream()
//                .map(this::hechoToDTO)
//                .toList();
//
//        if(hechosProxyPage != null) {
//            total = hechosProxyPage.getTotalElements() + hechosPage.getTotalElements();
//            List<HechoOutputDTO> hechosBDDMasProxy = hechosProxyPage.getContent().stream().map(this::hechoToDTO).collect(Collectors.toList());
//            hechosBDDMasProxy.addAll(hechosDTO);
//            return new PageResponse<>(hechosBDDMasProxy, page, size,total);
//        }
//        else {
//            total = hechosPage.getTotalElements();
//            return new PageResponse<>(hechosDTO, page, size,total);
//        }
//
//
//    }


    public Page<Hecho> paginarHechos(Integer page, Integer size, QueryParamsHechoInputDTO params ){
        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime fechaDesde;
        LocalDateTime fechaHasta;


        System.out.println("Filtro fuente recibido (original): " + params.getFuente());
        System.out.println("Filtro fuente normalizado: " + normalizador.normalizarONull(params.getFuente()));

        String categoria = normalizador.normalizarONull(params.getCategoria());
        String provincia = normalizador.normalizarONull(params.getProvincia());
        String fuente = normalizador.normalizarONull(params.getFuente());
        if(params.getFecha_acontecimiento_desde() != null){
            fechaDesde = LocalDateTime.parse(params.getFecha_acontecimiento_desde());
            fechaHasta = LocalDateTime.parse(params.getFecha_acontecimiento_hasta());
        }
        else{
            fechaDesde = null;
            fechaHasta = null;
        }


        return hechoRepository.filtrarPorParametros(
                categoria,
                params.getFecha_reporte_desde(),
                params.getFecha_reporte_hasta(),
                fechaDesde,
                fechaHasta,
                provincia,
                fuente,
                pageable
        );
    }

    @Override
    public PageResponse<HechoOutputDTO> FiltrarPorParamsPaginados(QueryParamsHechoInputDTO params, Integer page, Integer size){

        // Normalizar todos los filtros al principio
        params.setCategoria(normalizador.normalizarONull(params.getCategoria()));
        params.setProvincia(normalizador.normalizarONull(params.getProvincia()));
        params.setFuente(params.getFuente());

        int half = Math.max(1, size / 2);

        // Nuevo: ¿hay filtro por provincia activo?
        boolean tieneFiltroProvincia = params.getProvincia() != null;
        PageResponse<Hecho> hechosProxyPage = null;
        if(!tieneFiltroProvincia){

            try {
                hechosProxyPage = serviceProxy.obtenerHechosProxy(params, page, half)
                        .filter(Objects::nonNull)
                        .block();
                System.out.println("LLEGARON LOS HECHOS DE PROXY");
            } catch (Exception ex) {
                System.err.println("Error al conectar con el servicio proxy: " + ex.getMessage());
            }

            // Normalizar hechos del proxy (SIN NPE)
            if (hechosProxyPage != null && hechosProxyPage.getContent() != null) {
                hechosProxyPage.getContent().forEach(h -> {
                    if (h.getTitulo() != null)
                        h.setTitulo(normalizador.normalizar(h.getTitulo()));

                    if (h.getCategoria() != null && h.getCategoria().getTipo() != null)
                        h.getCategoria().setTipo(normalizador.normalizar(h.getCategoria().getTipo()));

                    if (h.getFuente() != null && h.getFuente().getNombre() != null)
                        h.getFuente().setNombre(h.getFuente().getNombre());
                });
            }
        }


        // Obtener hechos de base
        Page<Hecho> hechosPageBDD = paginarHechos(page, half, params);

        // Combinar páginas
        List<HechoOutputDTO> resultado = new ArrayList<>();

        resultado.addAll(
                hechosPageBDD.getContent().stream()
                        .map(this::hechoToDTO)
                        .toList()
        );

        if (hechosProxyPage != null && hechosProxyPage.getContent() != null)
            resultado.addAll(
                    hechosProxyPage.getContent().stream()
                            .map(this::hechoToDTO)
                            .toList()
            );



        Long total = hechosPageBDD.getTotalElements() +
                (hechosProxyPage != null ? hechosProxyPage.getTotalElements() : 0);

        int totalPages = (int) Math.ceil((double) total / size);

        return new PageResponse<>(resultado, page, size, total, totalPages);
    }









    public HechoOutputDTO hechoToDTO(Hecho hecho) {
        HechoOutputDTO dto = new HechoOutputDTO();
        Optional.ofNullable(hecho.getId())
                .ifPresent(dto::setIdInterno);

        Optional.ofNullable(hecho.getTitulo())
                .ifPresent(dto::setTitulo);

        Optional.ofNullable(hecho.getDescripcion())
                .ifPresent(dto::setDescripcion);

        Optional.ofNullable(hecho.getCategoria())
                .map(Categoria::getTipo)
                .ifPresent(dto::setCategoria);

        Optional.ofNullable(hecho.getFuente())
                .map(Fuente::getNombre)
                .ifPresent(dto::setFuente);

        Optional.ofNullable(hecho.getUbicacion())
                .map(Ubicacion::getLatitud)
                .ifPresent(dto::setLatitud);

        Optional.ofNullable(hecho.getUbicacion())
                .map(Ubicacion::getLongitud)
                .ifPresent(dto::setLongitud);

        Optional.ofNullable(hecho.getFechaDelHecho())
                .map(f -> f.format(DateTimeFormatter.ISO_DATE_TIME))
                .ifPresent(dto::setFechaDelHecho);

        Optional.ofNullable(hecho.getFechaDeCarga())
                .map(f -> f.format(DateTimeFormatter.ISO_DATE_TIME))
                .ifPresent(dto::setFechaDeCarga);

        Optional.ofNullable(hecho.getFechaActualizacion())
                .map(f -> f.format(DateTimeFormatter.ISO_DATE_TIME))
                .ifPresent(dto::setFechaDeActualizacion);

        Optional.ofNullable(hecho.getContenidosMultimedia())
                .map(list -> list.stream()
                        .map(this::mappearCMDTO)
                        .toList())
                .ifPresent(dto::setCmDTO);

        return dto;
    }

    private ContenidoMultimediaDTO mappearCMDTO (ContenidoMultimedia contenidoMultimedia){
        ContenidoMultimediaDTO cmDTO = new ContenidoMultimediaDTO();

        cmDTO.setRuta(contenidoMultimedia.getRuta());
        cmDTO.setTipo(contenidoMultimedia.getTipo().toString());

        return cmDTO;
    }

    @Override
    public HechoOutputDTO mostrarHecho(Long id){
        Hecho hecho = this.hechoRepository.findById(id).get();
        hecho.setCantVecesPedidoDetalle(hecho.getCantVecesPedidoDetalle() + 1);
        hechoRepository.save(hecho);
        return this.hechoToDTO(hecho);
    }


    @Override
    public List<HechoOutputDTO> obtenerTop3HechosMasPedidos() {
        List<Hecho> hechos;

        try {
            hechos = hechoRepository.findAll();
        } catch (Exception ex) {
            System.err.println("Error al obtener hechos: " + ex.getMessage());
            return Collections.emptyList();
        }

        if (hechos == null || hechos.isEmpty()) {
            return Collections.emptyList();
        }
        hechos = hechos.stream().filter(hecho -> hecho.getEliminado().equals(false)).toList();
        // Normalización igual que tu lógica
        hechos.forEach(h -> h.setTitulo(normalizador.normalizar(h.getTitulo())));
        hechos.forEach(h -> h.getCategoria().setTipo(normalizador.normalizar(h.getCategoria().getTipo())));
        hechos.forEach(h -> h.getFuente().setNombre(h.getFuente().getNombre()));

        return hechos.stream()
                .sorted(Comparator.comparingLong(Hecho::getCantVecesPedidoDetalle).reversed())
                .limit(3)
                .map(this::hechoToDTO)
                .collect(Collectors.toList());
    }

}
