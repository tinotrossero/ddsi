package org.Agregador.controllers;

import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.dtos.output.CategoriaDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IColeccionService;
import org.Agregador.services.IHechoService;
import org.Agregador.services.impl.AServiceSolicitudEliminacion;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;


@RestController
@RequestMapping
@CrossOrigin(origins = "http://localhost:8001")
public class AgregadorControllerPublico {
    private final IColeccionService coleccionService;
    private final IAServiceSolicitudEliminacion iaServiceSolicitudEliminacion;
    private final IHechoService hechoService;
    private static final Logger logger = Logger.getLogger(AgregadorControllerPublico.class.getName());

    public AgregadorControllerPublico(IColeccionService coleccionService, IAServiceSolicitudEliminacion iaServiceSolicitudEliminacion, IHechoService hechoService){
        this.coleccionService = coleccionService;
        this.hechoService = hechoService;
        this.iaServiceSolicitudEliminacion = iaServiceSolicitudEliminacion;
    }


    @GetMapping("/api/publico/hechos")
    public PageResponse<HechoOutputDTO> obtenerHechosConParam(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fecha_reporte_desde,
            @RequestParam(required = false) String fecha_reporte_hasta,
            @RequestParam(required = false) String fecha_acontecimiento_desde,
            @RequestParam(required = false) String fecha_acontecimiento_hasta,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false) String fuente,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "200") Integer size
    )
    {
        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria,
         fecha_reporte_desde,
          fecha_reporte_hasta,
           fecha_acontecimiento_desde,
            fecha_acontecimiento_hasta,
             provincia,
             fuente);
        return hechoService.FiltrarPorParamsPaginados(params, page, size);
    }

    @GetMapping("/api/publico/colecciones")
    public List<ColeccionOutputDTO> obtenerColecciones() {
        System.out.println(">>> [BACK] Llego pedido de colecciones ");
        return coleccionService.devuelveColeccionesDisponibles();

    }

    @GetMapping("/api/publico/colecciones/{identificador}/hechos")
    public PageResponse<HechoOutputDTO> obtenerHechosDeColeccionConNavegacion(
            @PathVariable("identificador") Long idColeccion,
            @RequestParam(defaultValue = "IRRESTRICTA") String modoNav,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fecha_reporte_desde,
            @RequestParam(required = false) String fecha_reporte_hasta,
            @RequestParam(required = false) String fecha_acontecimiento_desde,
            @RequestParam(required = false) String fecha_acontecimiento_hasta,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false) String fuente,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "100") Integer size
    ) {
        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta, provincia, fuente);

        if(!Objects.equals(modoNav, "CURADA"))
            return coleccionService.filtrarHechosDeColeccionPaginados(idColeccion, params, page, size);
        else
            return coleccionService.navegacionCuradaPaginada(idColeccion, params, page, size);
    }

    @PostMapping("/api/publico/solicitud")
    public void crearSolicitud(@RequestBody SolicitudInputDTO solicitudInputDTO){
        logger.info("Llego Solicitud a controller");
        iaServiceSolicitudEliminacion.recibirSolicitud(solicitudInputDTO);

    }

    @GetMapping("/api/publico/hechos/{id}")
    public HechoOutputDTO obtenerDetallesHecho(@PathVariable Long id){
        return this.hechoService.mostrarHecho(id);
    }

    @GetMapping("/api/publico/hechos/top")
    public List<HechoOutputDTO> obtenerTop3Hechos() {
        return hechoService.obtenerTop3HechosMasPedidos();
    }

    @GetMapping("/api/publico/colecciones/top")
    public ColeccionOutputDTO obtenerColeccionConMasHechos() {
        return coleccionService.obtenerColeccionConMasHechos();
    }

    //@PreAuthorize("hasAuthority('PERMISSION_SUBIR_HECHO')")
    @GetMapping("/api/publico/categorias")
    public List<CategoriaDTO> obtenerCategorias() {
        return coleccionService.obtenerTodasLasCategorias();
    }

}
