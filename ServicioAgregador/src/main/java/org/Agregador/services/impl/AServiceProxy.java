package org.Agregador.services.impl;


import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import org.Agregador.models.dtos.input.ProxyInputDTO;
import org.Agregador.models.dtos.input.ProxyJsonHechosResponseDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.repository.ICategoriaRepository;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.services.IAServiceProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;


@Service
public class AServiceProxy implements IAServiceProxy {

    @Autowired
    private ICategoriaRepository categotriaRepository;
    private IFuenteRepository fuenteRepository;

    private final WebClient proxyWebClient;

    public AServiceProxy(WebClient.Builder webClientBuilder) {
        this.proxyWebClient = webClientBuilder.baseUrl("http://localhost:8083").build();
    }

    // Optional.ofNullable(...) -> Si el atributo es null no lo incluye en la peticion.
    @Override
    public Mono<List<Hecho>> obtenerHechosProxy(QueryParamsHechoInputDTO queryParamsHechoInputDTO) {
        return proxyWebClient
            .get()
            .uri(uriBuilder -> uriBuilder
                    .path("/hechos")
                    .queryParamIfPresent("categoria", Optional.ofNullable(queryParamsHechoInputDTO.categoria))
                    .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(queryParamsHechoInputDTO.fecha_reporte_desde))
                    .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(queryParamsHechoInputDTO.fecha_reporte_hasta))
                    .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(queryParamsHechoInputDTO.fecha_acontecimiento_desde))
                    .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(queryParamsHechoInputDTO.fecha_acontecimiento_hasta))
                    .queryParamIfPresent("lat", Optional.ofNullable(queryParamsHechoInputDTO.lat))
                    .queryParamIfPresent("lon", Optional.ofNullable(queryParamsHechoInputDTO.lon))
                    .build())
            .retrieve()
            .bodyToMono(ProxyJsonHechosResponseDTO.class)
            .flatMapMany(dto -> Flux.fromIterable(dto.getData())) // de Mono<List<DTO>> a Flux<DTO>
            .map(this::DTOtoHecho) // convierte cada DTO a Hecho
            .collectList(); // vuelve a Mono<List<Hecho>>
    }


    private Hecho DTOtoHecho(ProxyInputDTO hechoDTO) {
        Fuente fuente;
        if(!fuenteRepository.existe(hechoDTO.getFuenteId())) {
            fuente = new Fuente(TipoFuente.PROXY, hechoDTO.getFuenteId());
            fuenteRepository.guardar(fuente);
        }
        else
            fuente = fuenteRepository.obtenerFuentePorId(Long.parseLong(hechoDTO.getFuenteId()));

        return new Hecho(
                hechoDTO.getIdExterno(),
            hechoDTO.getTitulo(),
            hechoDTO.getDescripcion(),
            categotriaRepository.buscarTipo(hechoDTO.getCategoria()),
            new Ubicacion(hechoDTO.getLatitud(),hechoDTO.getLongitud()),
            LocalDateTime.parse(hechoDTO.getFechaDelHecho(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            LocalDateTime.parse(hechoDTO.getCreated_at(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            LocalDateTime.parse(hechoDTO.getUpdated_at(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            fuente
        );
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

