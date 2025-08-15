package org.Agregador.controllers;

import org.Agregador.models.dtos.input.ColeccionInputDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@CrossOrigin(origins = "http://localhost:8181")
public class AgregadorControllerAdministrativo {
    @Autowired
    private IColeccionService coleccionService;
    @Autowired
    private IAServiceSolicitudEliminacion serviceSolicitudEliminacion;

    public AgregadorControllerAdministrativo(IColeccionService coleccionService, IAServiceSolicitudEliminacion solicitud){
        this.coleccionService = coleccionService;
        this.serviceSolicitudEliminacion = solicitud;
    }

    @PostMapping("/api/coleccion")
    public void crearColeccion(@RequestBody ColeccionInputDTO coleccionInputDTO)
    {
         coleccionService.crearColeccion(coleccionInputDTO);
    }

    @DeleteMapping("/coleccion/:{identificador}")
    public void eliminarColeccion(@PathVariable("identificador") String id)
    {
        Long idColeccion = Long.parseLong(id);
        coleccionService.eliminarColeccion(idColeccion);
    }

    @PatchMapping("/coleccion/:{identificador}")
    public void actualizarColeccion(@RequestBody ColeccionInputDTO coleccionInputDTO, @PathVariable String identificador) {
        coleccionService.actualizarColeccion(coleccionInputDTO);
    }

    @GetMapping("/colecciones")
    public List<ColeccionOutputDTO> obtenerColeccion() {
       return coleccionService.devuelveColeccionesDisponibles();
    }


    @GetMapping("/colecciones/{identificador}/hechos")
    public List<HechoOutputDTO> obtenerHechosDeColeccion(
            @PathVariable("identificador") String idColeccion,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fecha_reporte_desde,
            @RequestParam(required = false) String fecha_reporte_hasta,
            @RequestParam(required = false) String fecha_acontecimiento_desde,
            @RequestParam(required = false) String fecha_acontecimiento_hasta,
            @RequestParam(required = false) String latitud,
            @RequestParam(required = false) String longitud
    ) {
        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta, latitud, longitud);
        long id = Long.parseLong(idColeccion);
        return coleccionService.filtrarHechosDeColeccion(id, params);
    }


    @PostMapping("/colecciones/{identificador}/cambiarConsenso")
    public Boolean modificarConsensoDeColeccion(
            @PathVariable("identificador") String idColeccion,
            @RequestParam("unConsenso") String nuevoConsenso){
        return coleccionService.cambiarConsenso(idColeccion,nuevoConsenso);

        ///colecciones/1234/cambiarConsenso?consenso=unConsenso
    }

    // El FRONT debería guardar los ids de las fuentes y colecciones existentes para que el admin
    // elija entre esos al momento de hacer la solicitud.
    @PostMapping("/colecciones/{identificador}/agregarFuente")
    public void agregarFuente(
            @PathVariable("identificador") String idColeccion,
            @RequestParam("idFuente") String rutaFuente){
        Long idCole = Long.parseLong(idColeccion);
        coleccionService.agregarFuente(idCole, rutaFuente);
    }
    @PostMapping("/colecciones/{identificador}/eliminarFuente")
    public void eliminarFuente(
            @PathVariable("identificador") String idColeccion,
            @RequestParam("IdFuente") String rutaFuente){
        Long idCole = Long.parseLong(idColeccion);
        coleccionService.eliminarFuente(idCole, rutaFuente);
    }



    //SOLICITUDES
    @PostMapping("/solicitudes/{identificador}/aceptar")
    public void aceptarSolicitud(
            @PathVariable("identificador") String idSolicitud){
        serviceSolicitudEliminacion.aceptarSolicitud(Long.valueOf(idSolicitud));
    }
    @PostMapping("/solicitudes/{identificador}/rechazar")
    public void rechazarSolicitud(
            @PathVariable("identificador") String idSolicitud){
        serviceSolicitudEliminacion.rechazarSolicitud(Long.valueOf(idSolicitud));
    }



}
