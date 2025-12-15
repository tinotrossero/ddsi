package org.Agregador.controllers;

import org.Agregador.models.dtos.input.HechoDinamicoDTO;

import org.Agregador.services.IAServiceDinamica;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController()
@CrossOrigin(origins = "http://localhost:8001")
public class DinamicaController{
    private final IAServiceDinamica aServiceDinamica;

    public DinamicaController(IAServiceDinamica aServiceDinamica){
        this.aServiceDinamica = aServiceDinamica;
    }
    @GetMapping("/hechos/dinamica")
    public Mono<List<HechoDinamicoDTO>> pedirHechos() {
        return aServiceDinamica.obtenerHechosDinamica();
    }
}
