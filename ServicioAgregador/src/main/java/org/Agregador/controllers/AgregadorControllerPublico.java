package org.Agregador.controllers;

import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IColeccionService;
import org.Agregador.services.IHechoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;


@RestController
@RequestMapping
@CrossOrigin(origins = "http://localhost:8180")
public class AgregadorControllerPublico {
    private final IColeccionService coleccionService;
    private final IAServiceSolicitudEliminacion iaServiceSolicitudEliminacion;
    private final IHechoService hechoService;

    public AgregadorControllerPublico(IColeccionService coleccionService, IAServiceSolicitudEliminacion iaServiceSolicitudEliminacion, IHechoService hechoService){
        this.coleccionService = coleccionService;
        this.hechoService = hechoService;
        this.iaServiceSolicitudEliminacion = iaServiceSolicitudEliminacion;
    }


    @GetMapping("/hechos")
    public List<HechoOutputDTO> obtenerHechosConParam(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fecha_reporte_desde,
            @RequestParam(required = false) String fecha_reporte_hasta,
            @RequestParam(required = false) String fecha_acontecimiento_desde,
            @RequestParam(required = false) String fecha_acontecimiento_hasta,
            @RequestParam(required = false) String latitud,
            @RequestParam(required = false) String longitud
    )
    {
        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta, latitud, longitud);
        return hechoService.FiltrarPorParametros(params);
    }

    @GetMapping("/api/colecciones")
    public List<ColeccionOutputDTO> obtenerColecciones() {
        return coleccionService.devuelveColeccionesDisponibles();

    }

    @GetMapping("/colecciones/{identificador}/hechos")
    public List<HechoOutputDTO> obtenerHechosDeColeccionConNavegacion(
            @PathVariable("identificador") String idColeccion,
            @RequestParam(required = false) String modoNav,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fecha_reporte_desde,
            @RequestParam(required = false) String fecha_reporte_hasta,
            @RequestParam(required = false) String fecha_acontecimiento_desde,
            @RequestParam(required = false) String fecha_acontecimiento_hasta,
            @RequestParam(required = false) String latitud,
            @RequestParam(required = false) String longitud
    ) {
        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta, latitud, longitud);
        Long id = Long.parseLong(idColeccion);
        if(!Objects.equals(modoNav, "CURADA"))
            return coleccionService.filtrarHechosDeColeccion(id, params);
        else
            return coleccionService.navegacionCurada(id, params);
    }

    @PostMapping("/solicitud")
    public void crearSolicitud(@RequestBody SolicitudInputDTO solicitudInputDTO){
        iaServiceSolicitudEliminacion.recibirSolicitud(solicitudInputDTO);
    }



    
}
