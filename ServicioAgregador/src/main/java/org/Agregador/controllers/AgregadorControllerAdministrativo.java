package org.Agregador.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.Agregador.models.dtos.input.ColeccionInputDTO;
import org.Agregador.models.dtos.input.NombreFuenteDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;

import org.Agregador.models.dtos.output.ColeccionHechosDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.CriterioDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.SolicitudOutputDTO;
import org.Agregador.models.entities.CriteriosPertenencia.*;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IColeccionService;
import org.Agregador.services.IFuenteService;
import org.Agregador.services.impl.AServiceEstadisticas;
import org.Agregador.services.impl.AgregadorService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping
@CrossOrigin(origins = "http://localhost:8001")
public class AgregadorControllerAdministrativo {
    //@Autowired
    private final IColeccionService coleccionService;
    //@Autowired
    private final IAServiceSolicitudEliminacion serviceSolicitudEliminacion;
    private final AServiceEstadisticas aServiceEstadisticas;
     private final IFuenteService fuenteService;

    public AgregadorControllerAdministrativo(IColeccionService coleccionService, IAServiceSolicitudEliminacion solicitud, IFuenteService fuenteService, AgregadorService agregadorService, AServiceEstadisticas aServiceEstadisticas){
        this.coleccionService = coleccionService;
        this.serviceSolicitudEliminacion = solicitud;
      //  this.agregadorService = agregadorService;
        this.aServiceEstadisticas = aServiceEstadisticas;
        this.fuenteService = fuenteService;
    }

    @PreAuthorize("hasAuthority('PERMISSION_CREAR_COLECCION')")
    @PostMapping("/api/admin/coleccion")
    public void crearColeccion(@RequestBody ColeccionInputDTO coleccionInputDTO)
    {
         coleccionService.crearColeccion(coleccionInputDTO);
    }

    // @PreAuthorize("hasRole('Admin')")
    @DeleteMapping("/coleccion/{identificador}")
    public void eliminarColeccion(@PathVariable("identificador") Long id) {
        coleccionService.eliminarColeccion(id);
    }

    @PatchMapping("/coleccion")
    public void actualizarColeccion(@RequestBody ColeccionInputDTO coleccionInputDTO) {
        coleccionService.actualizarColeccion(coleccionInputDTO);
    }

    @GetMapping("/coleccion/{idColeccion}")
    public ColeccionOutputDTO obtenerColeccion(@PathVariable Long idColeccion){
        return coleccionService.obtenerColeccion(idColeccion);
    }
//
//    @GetMapping("/colecciones")
//    public List<ColeccionOutputDTO> obtenerColeccion() {
//       return coleccionService.devuelveColeccionesDisponibles();
//    }


//    @GetMapping("/colecciones/{identificador}/hechosAdmin")
//    public List<HechoOutputDTO> obtenerHechosDeColeccion(
//            @PathVariable("identificador") String idColeccion,
//            @RequestParam(required = false) String categoria,
//            @RequestParam(required = false) String fecha_reporte_desde,
//            @RequestParam(required = false) String fecha_reporte_hasta,
//            @RequestParam(required = false) String fecha_acontecimiento_desde,
//            @RequestParam(required = false) String fecha_acontecimiento_hasta,
//            @RequestParam(required = false) String latitud,
//            @RequestParam(required = false) String longitud
//    ) {
//        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta, latitud, longitud);
//        long id = Long.parseLong(idColeccion);
//        return coleccionService.filtrarHechosDeColeccion(id, params);
//    }


    @PostMapping("/colecciones/{identificador}/cambiarConsenso/{unConsenso}")
    public Boolean modificarConsensoDeColeccion(
            @PathVariable("identificador") String idColeccion,
            @PathVariable("unConsenso") String nuevoConsenso){
        return coleccionService.cambiarConsenso(idColeccion,nuevoConsenso);

    }

    // El FRONT debería guardar los ids de las fuentes y colecciones existentes para que el admin
    // elija entre esos al momento de hacer la solicitud.
    @PostMapping("/colecciones/{identificador}/agregarFuente/{idFuente}")
    public void agregarFuente(
            @PathVariable("identificador") Long idColeccion,
            @RequestParam("idFuente") Long idInterno){
        coleccionService.agregarFuente(idColeccion, idInterno);
    }
    @PostMapping("/colecciones/{identificador}/eliminarFuente/{idFuente}")
    public void eliminarFuente(
            @PathVariable("identificador") Long idColeccion,
            @PathVariable("idFuente") Long idInterno){
        //Long idCole = Long.parseLong(idColeccion);
        coleccionService.eliminarFuente(idColeccion, idInterno);
    }


    //SOLICITUDES
    @GetMapping("/api/admin/solicitudes/pendientes")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<SolicitudOutputDTO> obtenerSolicitudesPendientes(HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("userId");

        if (adminId == null) {
            throw new RuntimeException("Usuario no autenticado");
        }

        List<SolicitudDeEliminacion> solicitudes = serviceSolicitudEliminacion.obtenerSolicitudesPendientesPorAdmin(adminId);

        return solicitudes.stream()
                .map(this::convertirASolicitudOutputDTO)
                .collect(Collectors.toList());
    }

    private SolicitudOutputDTO convertirASolicitudOutputDTO(SolicitudDeEliminacion solicitud) {
        SolicitudOutputDTO dto = new SolicitudOutputDTO();
        dto.setId(solicitud.getId());
        dto.setIdHecho(solicitud.getHecho_id());
        dto.setDescripcion(solicitud.getDescripcion());
        dto.setNombreUsuario(solicitud.getNombreUsuario());
        dto.setAdminId(solicitud.getAdminId());
        return dto;
    }



    @PostMapping("/api/admin/solicitudes/eliminacion/{id}/aceptar")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void aceptarSolicitudEliminacionApi(@PathVariable("id") Long idSolicitud) {
        System.out.println(">>> [BACK] Aceptando solicitud de eliminación ID = " + idSolicitud);
        serviceSolicitudEliminacion.aceptarSolicitud(idSolicitud);
    }


    @PostMapping("/api/admin/solicitudes/eliminacion/{id}/rechazar")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void rechazarSolicitudEliminacion(@PathVariable("id") Long idSolicitud) {
        serviceSolicitudEliminacion.rechazarSolicitud(idSolicitud);
    }



    @PreAuthorize("hasAuthority('PERMISSION_CREAR_COLECCION')")
    @GetMapping("/criterio-de-pertenencia")
    public List<CriterioDTO> obtenerCriteriosDePertenencia(){
        List<CriterioPertenencia> criterios = coleccionService.obtenerCriteriosDePertenencia();
        return criterios.stream()
                .map(this::convertirACriterioDTO)
                .toList();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/fuentes/notificar-nueva-fuente")
    public void notificarNuevaFuente(@RequestBody(required = true)  String nombreFuente) {
        NombreFuenteDTO nombreFuenteDTO = new NombreFuenteDTO(nombreFuente,"ESTATICA");
        fuenteService.cargarFuentes(List.of(nombreFuenteDTO));
        
    }

    private CriterioDTO convertirACriterioDTO(CriterioPertenencia criterio) {
        var criterioDTO = new CriterioDTO();
        criterioDTO.setId(criterio.getId());
        criterioDTO.setDescripcion(criterio.getDescripcion());
        if(criterio instanceof CriterioFecha criterioTemporal){
            criterioDTO.setFecha_inicial(criterioTemporal.getFecha_inicial().toString());
            criterioDTO.setFecha_final(criterioTemporal.getFecha_final().toString());
        } else if (criterio instanceof CriterioUbicacion criterioGeografico) {
            criterioDTO.setReferencia_ubicacion(criterioGeografico.getUbicacion().getReferencia());
        }else if (criterio instanceof CriterioTitulo criterioTitulo) {
            criterioDTO.setTitulo(criterioTitulo.getTitulo());
        }else if (criterio instanceof CriterioCategoria criterioCategoria) {
            criterioDTO.setTipo_categoria(criterioCategoria.getCategoria().getTipo());
        }

        return criterioDTO;
        
    }


    }



