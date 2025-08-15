package org.Agregador.controllers;

import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.services.IAServiceEstatica;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class EstaticaController{
    IAServiceEstatica aServiceEstatica;
    @GetMapping("/hechos")
    public Boolean pedirHechos() {
        aServiceEstatica.obtenerHechosEstatica().subscribe();
        return true;
    }

}
