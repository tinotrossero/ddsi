package org.ServicioDinamico.controllers;

import org.ServicioDinamico.models.dtos.input.HechoInputDTO;
import org.ServicioDinamico.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@Controller
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    @PostMapping("/hecho")
    public void subirHecho(HechoInputDTO hechoInputDTO){
        hechoService.subirHecho(hechoInputDTO);
    }

    @PutMapping("/hecho")
    public void editarHecho(HechoInputDTO hechoInputDTO){
        hechoService.editarHecho(hechoInputDTO);
    }
}
