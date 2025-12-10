package org.Agregador.services.impl;


import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.HechoProxyDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.NombreFuenteODTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.repository.ICategoriaRepository;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.services.IAServiceProxy;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
public class AServiceProxy implements IAServiceProxy {

    private final ICategoriaRepository categoriaRepository;
    private final IFuenteRepository fuenteRepository;
    NormalizadorStrings normalizador;
    private final WebClient proxyWebClient;

    public AServiceProxy(WebClient.Builder webClientBuilder, ICategoriaRepository categoriaRepository, IFuenteRepository fuenteRepository, NormalizadorStrings normalizador) {
        this.proxyWebClient = webClientBuilder.baseUrl("http://localhost:8040").build();
        this.categoriaRepository = categoriaRepository;
        this.fuenteRepository = fuenteRepository;
        this.normalizador = normalizador;
    }

//    @Override
//    public Mono<PageResponse<Hecho>> obtenerHechosProxy(QueryParamsHechoInputDTO queryParamsHechoInputDTO, Integer page, Integer size) {
//        return proxyWebClient
//                .get()
//                .uri(uriBuilder -> uriBuilder
//                        .path("/hechos/proxy")
//                        .queryParam("page", page)
//                        .queryParam("size", size)
//                        .queryParamIfPresent("categoria", Optional.ofNullable(queryParamsHechoInputDTO.categoria))
//                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(queryParamsHechoInputDTO.fecha_reporte_desde))
//                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(queryParamsHechoInputDTO.fecha_reporte_hasta))
//                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(queryParamsHechoInputDTO.fecha_acontecimiento_desde))
//                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(queryParamsHechoInputDTO.fecha_acontecimiento_hasta))
//                        .queryParamIfPresent("lat", Optional.ofNullable(queryParamsHechoInputDTO.provincia))
//                        .build())
//                .retrieve()
//                .bodyToFlux(HechoProxyDTO.class)
//                .collectList();
//                );
//    }

    // Optional.ofNullable(...) -> Si el atributo es null no lo incluye en la peticion.
    // Así se vería un get con los params categoria y fecha de reporte
    // /hechos/proxy?page=0&size=100&categoria=SALUD&fecha_reporte_desde=2025-01-01
    @Override
    public Mono<PageResponse<Hecho>> obtenerHechosProxy(QueryParamsHechoInputDTO queryParamsHechoInputDTO, Integer page, Integer size) {
        return proxyWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/proxy/hechos")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .queryParamIfPresent("categoria", Optional.ofNullable(queryParamsHechoInputDTO.categoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(queryParamsHechoInputDTO.fecha_reporte_desde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(queryParamsHechoInputDTO.fecha_reporte_hasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(queryParamsHechoInputDTO.fecha_acontecimiento_desde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(queryParamsHechoInputDTO.fecha_acontecimiento_hasta))
                        .queryParamIfPresent("provincia", Optional.ofNullable(queryParamsHechoInputDTO.provincia))
                        .queryParamIfPresent("fuente", Optional.ofNullable(queryParamsHechoInputDTO.fuente))
                        .build())
                .retrieve()
                .bodyToFlux(HechoProxyDTO.class)
                .map(this::DTOtoHecho)
                .collectList()
                .map(listaHechos -> {
                    long total = listaHechos.size();
                    int totalPages = (int) Math.ceil((double) total / size); // Calcular totalPages

                    return new PageResponse<>(
                            listaHechos,
                            page,
                            size,
                            total,
                            totalPages); // Usar la variable calculada
                });
    }





    @Override
    public Mono<Void> enviarFuentes(List<NombreFuenteODTO> rutas) {
        return proxyWebClient
                .post()
                .uri("http://localhost:8040/fuentes")
                .bodyValue(rutas)
                .retrieve()
                .bodyToMono(Void.class);
    }


    private Hecho DTOtoHecho(HechoProxyDTO dto) {
        Categoria categoria;
        Long id = dto.getId();
        String titulo = Optional.ofNullable(dto.getTitulo()).map(normalizador::normalizar).orElse(null);
        String descr = Optional.ofNullable(dto.getDescripcion()).map(normalizador::normalizar).orElse(null);
        String tipoCategoria = Optional.ofNullable(dto.getCategoria())
                .map(normalizador::normalizar)
                .orElse(null);
        if(tipoCategoria != null && !categoriaRepository.existsByTipo(tipoCategoria)) {
            categoria = new Categoria(tipoCategoria);
            categoriaRepository.save(categoria);
        }
        Ubicacion ubicacion = new Ubicacion(dto.getLatitud(), dto.getLongitud());

        LocalDateTime fechaDelHecho = Optional.ofNullable(dto.getFecha_hecho())
                .map(LocalDateTime::parse)
                .orElse(null);
        LocalDateTime fechaDeCarga = Optional.ofNullable(dto.getCreated_at())
                .map(LocalDateTime::parse)
                .orElse(null);
        LocalDateTime fechaActualizacion = Optional.ofNullable(dto.getUpdated_at())
                .map(LocalDateTime::parse)
                .orElse(null);
        Fuente fuente = fuenteRepository.findFuenteById(dto.getId(), TipoFuente.PROXY);

        return new Hecho(id, titulo, descr, categoriaRepository.findByTipo(tipoCategoria).get(), ubicacion, fechaDelHecho, fechaDeCarga, fechaActualizacion, fuente);


    }

    @Override
    public Mono<Void> bajaFuente(String ruta) {
        return proxyWebClient
                .method(HttpMethod.DELETE)
                .uri("http://localhost:8040/fuente")
                .bodyValue(ruta)
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Mono<Void> eliminarHecho(Long id) {
        return proxyWebClient
                .method(HttpMethod.DELETE)
                .uri("http://localhost:8040/hecho")
                .bodyValue(id)
                .retrieve()
                .bodyToMono(Void.class);
    }

    /// --> Por ahora consideramos que los hechos que vienen de PROXY no tienen multimedia.
//    public ContenidoMultimedia mapperContenidoMultimedia (ContenidoMultimediaDTO dto){
//        ContenidoMultimedia contenidoMultimedia= new ContenidoMultimedia();
//
//        contenidoMultimedia.setRuta(dto.getRuta());
//        TipoMultimedia tipo = TipoMultimedia.valueOf(dto.getTipo().toUpperCase());
//        contenidoMultimedia.setTipo(tipo);
//
//        return contenidoMultimedia;
//    }
}

