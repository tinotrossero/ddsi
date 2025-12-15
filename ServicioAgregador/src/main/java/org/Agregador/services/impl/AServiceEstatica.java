package org.Agregador.services.impl;


import org.Agregador.models.dtos.input.HechoEstaticoDTO;
import org.Agregador.models.dtos.output.NombreFuenteODTO;
import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.entities.Coleccion.TipoFuente;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.services.IAServiceEstatica;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;


@Service
public class AServiceEstatica implements IAServiceEstatica {

    private final WebClient estaticaWebClient;
    IFuenteRepository fuenteRepository;

    public AServiceEstatica(WebClient.Builder webClientBuilder, IFuenteRepository fuenteRepository){
        System.out.println(">>> Spring está creando AServiceEstatica con WebClientBuilder: " + webClientBuilder);
        this.estaticaWebClient = webClientBuilder.baseUrl("http://localhost:8020").build();
        this.fuenteRepository = fuenteRepository;
    }


    @Override
//    public Mono<List<HechoEstaticoDTO>> obtenerHechosEstatica() {
//        return estaticaWebClient
//                .get()
//                .uri("http://localhost:8020/hechos/estatica")
//                .retrieve()
//                .bodyToFlux(HechoEstaticoDTO.class)
//             //   .doOnNext(dto -> System.out.println("Recibido: " + dto.getId()))
//                .collectList();
//    }

    public Mono<List<HechoEstaticoDTO>> obtenerHechosEstatica() {
        return estaticaWebClient
                .get()
                .uri("http://localhost:8020/hechos/estatica")
                .retrieve()
                .bodyToFlux(HechoEstaticoDTO.class)
                .collectList()
//                .doOnSubscribe(sub -> System.out.println("Intentando conectar al servicio de hechos estáticos..."))
//                doOnError(ex -> System.err.println("⚠️ Error al conectar con hechos estáticos: " + ex.getMessage()))
                .onErrorResume(ex -> {
                    // Manejo controlado del error: devuelvo lista vacía
                    System.err.println("Servicio de hechos estáticos no disponible, devolviendo lista vacía.");
                    return Mono.just(Collections.emptyList());
                });
    }


//    public Mono<Void> enviarFuentes(List<NombreFuenteODTO> nombres_fuentes) {
//        return estaticaWebClient
//                .post()
//                .uri("http://localhost:8020/fuentes")
//                .bodyValue(nombres_fuentes)
//                .retrieve()
//                .bodyToFlux(Long.class)
//                .collectList()
//                .flatMap(listaDeIds ->asignarIdExterno(listaDeIds, nombres_fuentes));
//    }
    @Override
    public Mono<Void> enviarFuentes(List<NombreFuenteODTO> nombres_fuentes) {
        return estaticaWebClient
                .post()
                .uri("http://localhost:8020/fuentes")
                .bodyValue(nombres_fuentes)
                .retrieve()
                .bodyToFlux(Long.class)
                .collectList()
                .flatMap(listaDeIds -> asignarIdExterno(listaDeIds, nombres_fuentes))
//                .doOnSubscribe(sub -> System.out.println("Intentando enviar fuentes al servicio externo..."))
//                .doOnError(ex -> System.err.println("⚠️ Error al enviar fuentes: " + ex.getMessage()))
                .onErrorResume(ex -> {
                    System.err.println("No se pudo conectar con el servicio de fuentes. Se omite el envío.");
                    return Mono.empty();
                });
    }


    private Mono<Void> asignarIdExterno(List<Long> ids, List<NombreFuenteODTO> nombres) {
        System.out.println("IDs recibidos: " + ids);
        return Flux.fromIterable(ids)
                .flatMap(id -> Mono.fromRunnable(() -> guardarPorIdExterno(id, nombres.get(ids.indexOf(id)))))
                .then(); // devuelve Mono<Void>
    }

    public void guardarPorIdExterno(Long id, NombreFuenteODTO  nombre) {
       Fuente fuente = fuenteRepository.findFuenteByNombre(nombre.getNombre(), TipoFuente.ESTATICA);
       if(fuente != null){
           fuente.setIdExterno(id);
           fuenteRepository.save(fuente);
       }
    }

    @Override
    public Mono<Void> bajaFuente(String ruta) {
        return estaticaWebClient
                .method(HttpMethod.DELETE)
                .uri("http://localhost:8020/fuente")
                .bodyValue(ruta)
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Mono<Void> eliminarHecho(Long id) {
        return estaticaWebClient
                .method(HttpMethod.DELETE)
                .uri("http://localhost:8020/hecho")
                .bodyValue(id)
                .retrieve()
                .bodyToMono(Void.class);
    }

}
