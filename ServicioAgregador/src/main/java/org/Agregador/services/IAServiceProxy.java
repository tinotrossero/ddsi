package org.Agregador.services;

import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.NombreFuenteODTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.Coleccion.Hecho;
import reactor.core.publisher.Mono;
import java.util.List;

public interface IAServiceProxy {

    Mono<PageResponse<Hecho>> obtenerHechosProxy(QueryParamsHechoInputDTO queryParamsHechoInputDTO, Integer page, Integer size);
    Mono<Void> enviarFuentes(List<NombreFuenteODTO> nombres);
    Mono<Void> bajaFuente(String ruta);
    Mono<Void> eliminarHecho(Long id);
}
