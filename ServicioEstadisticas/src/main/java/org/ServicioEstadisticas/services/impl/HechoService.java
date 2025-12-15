package org.ServicioEstadisticas.services.impl;

import org.ServicioEstadisticas.models.dtos.input.HechoInputDTO;
import org.ServicioEstadisticas.models.entities.Hecho;
import org.ServicioEstadisticas.models.repository.IHechoRepository;
import org.ServicioEstadisticas.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class HechoService implements IHechoService {

    @Autowired
    IHechoRepository hechoRepository;
    private final WebClient agregadorWebClient;

    public HechoService(WebClient.Builder webClientBuilder){
        System.out.println(">>> Spring está creando HechoService con WebClientBuilder: " + webClientBuilder);
        this.agregadorWebClient = webClientBuilder.baseUrl("http://localhost:8001").build();
    }


    @Override
    public void procesar_hechos() {
        Mono<List<HechoInputDTO>> hechos = obtenerHechos();
        hechos.subscribe(lista_hechos -> {
            hechoRepository.deleteAll();
            generar_hechos(lista_hechos);
        });
    }

    private Mono<List<HechoInputDTO>> obtenerHechos() {
        return agregadorWebClient
                .get()
                .uri("http://localhost:8001/estadisticas/hechos")
                .retrieve()
                .bodyToFlux(HechoInputDTO.class)
                .doOnNext(dto -> System.out.println("Recibido: " + dto.getIdInterno()))
                .collectList();
    }

    @Override
    public void generar_hechos(List<HechoInputDTO> hechos) {
        List<Hecho> hechosEntidades = hechos.stream()
                .map(hecho_input_dto -> new Hecho(
                        hecho_input_dto.getIdInterno(),
                        hecho_input_dto.getColeccion(),
                        hecho_input_dto.getTitulo(),
                        hecho_input_dto.getDescripcion(),
                        hecho_input_dto.getProvincia(),
                        hecho_input_dto.getCategoria(),
                        hecho_input_dto.getFechaDelHecho(),
                        hecho_input_dto.getFechaDeCarga(),
                        hecho_input_dto.getFechaDeActualizacion()
                ))
                .toList();

        hechoRepository.saveAll(hechosEntidades);
    }
}
