package org.Agregador.controllers;

import java.util.List;

import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IAgregadorService;
import org.Agregador.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class MetamapaController {

    @Autowired
    private IAgregadorService hechoService;

    @Autowired
    private IColeccionService coleccionService;

    @Autowired
    private IAServiceSolicitudEliminacion serviceSolicitudEliminacion;

    @GetMapping("/metamapa/hechos")
    public List<HechoOutputDTO> obtenerHechos() {
        //TODO: debemos aplicar un strategy de la búsqueda de hechos
        return hechoService.buscarHechos();
    }

    @GetMapping("/metamapa/colecciones")
    public List<ColeccionOutputDTO> obtenerColecciones() {
        return coleccionService.devuelveColeccionesDisponibles();
    }

    @GetMapping("/metamapa/hechos/{idColeccion}/hechos")
    public List<HechoOutputDTO> obtenerHechosDeColeccion(@PathVariable Long idColeccion) {
        return coleccionService.filtrarHechosDeColeccion(idColeccion, null);
    }

    @PostMapping("/metamapa/solicitudes")
    public void crearSolicitud(@RequestBody SolicitudInputDTO solicitudInputDTO){
        serviceSolicitudEliminacion.recibirSolicitud(solicitudInputDTO);
    }


}
