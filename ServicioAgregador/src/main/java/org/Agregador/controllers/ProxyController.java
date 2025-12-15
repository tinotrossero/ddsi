package org.Agregador.controllers;

import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.services.IAServiceProxy;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:8001")
public class ProxyController{
    private final IAServiceProxy aServiceProxy;
    public ProxyController(IAServiceProxy serviceProxy){
        this.aServiceProxy = serviceProxy;
    }

    @GetMapping("/hechos/proxy")
    public Mono<PageResponse<Hecho>> pedirHechos(@RequestBody QueryParamsHechoInputDTO queryParamsHechoInputDTO,
                                                          @RequestParam(defaultValue = "0") Integer page,
                                                          @RequestParam(defaultValue = "50") Integer size){
        return aServiceProxy.obtenerHechosProxy(queryParamsHechoInputDTO, page, size);
    }





}
