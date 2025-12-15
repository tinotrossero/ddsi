package org.Agregador.controllers;

import org.Agregador.models.dtos.input.NombreFuenteDTO;
import org.Agregador.models.dtos.output.FuenteDTO;
import org.Agregador.services.IFuenteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:8001")
public class FuenteController {

    private final IFuenteService fuenteService;

    public FuenteController(IFuenteService fuenteService) {
        this.fuenteService = fuenteService;
    }

    // OBTENER LAS FUENTES DE LOS SERVICIOS ESTÁTICO Y PROXY
    // LAS CARGA EL ADMIN
    @PostMapping("/fuentes")
    public void cargarFuentes(@RequestBody List<NombreFuenteDTO> nombres){
        fuenteService.cargarFuentes(nombres);
    }

    @DeleteMapping("/fuente/{id}")
    public void eliminarFuente(@PathVariable Long id){
        fuenteService.eliminarFuente(id);
    }

    @PreAuthorize("hasAuthority('PERMISSION_CREAR_COLECCION')")
    @GetMapping("/api/publico/fuentes")
    public List<FuenteDTO> obtenerFuentes(){
       return fuenteService.buscar();
    }

}
