package org.Agregador.controllers;

import org.Agregador.services.IAServiceDinamica;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class DinamicaController{
    IAServiceDinamica aServiceDinamica;
    @GetMapping("/hechos")
    public Boolean pedirHechos() {
        aServiceDinamica.obtenerHechosDinamica().subscribe();
        return true;
    }
}
