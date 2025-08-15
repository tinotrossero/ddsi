package org.Agregador.controllers;

import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.services.IAServiceProxy;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class ProxyController{
    IAServiceProxy aServiceProxy;
    @PostMapping("/hechos")
    public Boolean pedirHechos(@RequestBody QueryParamsHechoInputDTO queryParamsHechoInputDTO) {
        aServiceProxy.obtenerHechosProxy(queryParamsHechoInputDTO).subscribe();
        return true;
    }



}
