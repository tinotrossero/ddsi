package org.ServicioDinamico.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.ServicioDinamico.models.dtos.input.CreacionHechoInputDTO;
import org.ServicioDinamico.models.dtos.input.EdicionHechoInputDTO;
import org.ServicioDinamico.models.dtos.output.HechoOutputDTO;
import org.ServicioDinamico.services.IHechoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:8030")
public class HechoController {
    IHechoService hechoService;

    public HechoController(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    @PostMapping("/hecho")
    public void crearHecho(@RequestBody CreacionHechoInputDTO creacionHechoInputDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        this.hechoService.crearHecho(creacionHechoInputDTO, userId);
    }

    @PutMapping("/hecho/editar")
    public void editarHecho(@RequestBody EdicionHechoInputDTO edicionHechoInputDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        this.hechoService.editarHecho(edicionHechoInputDTO, userId);
    }

    @PutMapping("/hecho/editar-admin")
    public void editarHechoAdmin(@RequestBody EdicionHechoInputDTO edicionHechoInputDTO, HttpServletRequest request) {
        //Long userId = (Long) request.getAttribute("userId");
        this.hechoService.editarHechoAdmin(edicionHechoInputDTO);
    }

    @GetMapping("/hecho/{id}")
    public HechoOutputDTO editarHecho(@PathVariable Long id, HttpServletRequest request) {
        return this.hechoService.obtenerHechoPorId(id);
    }

    @GetMapping("/hechos/usuario/{id}")
    @PreAuthorize("hasRole('CONTRIBUYENTE')")
    public List<HechoOutputDTO> hechosEditables(@PathVariable Long id){
        return this.hechoService.devolverHechosEditables(id);
    }


    // PARA ACEPTAR EDICION
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/hecho/{id}/aprobar")
    public void aprobarHecho(@PathVariable Long id, HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("userId");
        this.hechoService.aprobarHecho(id, adminId);
    }

    // PARA RECHAZAR EDICION
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/hecho/{id}/rechazar")
    public void rechazarHecho(@PathVariable Long id, HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("userId");
        this.hechoService.rechazarHecho(id, adminId);
    }



    @DeleteMapping("/hechos")
    public boolean eliminarHecho(@RequestBody Long hecho_id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        this.hechoService.eliminarHecho(hecho_id, userId, role);
        return true;
    }

    @GetMapping("/hechos/dinamica")
    public List<HechoOutputDTO> devolverHechos() {
        return this.hechoService.devolverHechos();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/hechos/pendiente_validacion")
    public List<HechoOutputDTO> devolverHechoPendientesDeValidacion(HttpServletRequest request){
        Long adminId = (Long) request.getAttribute("userId");
        return hechoService.obtenerHechosPendientesDeValidacionPorAdmin(adminId);
    }

    
    // @GetMapping("/hechos/usuario/{idUsuario}")
    // public List<HechoOutputDTO> obtenerHechosDelUsuario(@PathVariable Long idUsuario) {
    //     return hechoService.obtenerHechosDelUsuario(idUsuario);
    // }

}

