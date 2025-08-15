package org.Agregador.services;

import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.entities.Coleccion.Hecho;
import reactor.core.publisher.Mono;
import java.util.List;

public interface IAServiceProxy {

  public Mono<List<Hecho>> obtenerHechosProxy(QueryParamsHechoInputDTO queryParamsHechoInputDTO);
}
