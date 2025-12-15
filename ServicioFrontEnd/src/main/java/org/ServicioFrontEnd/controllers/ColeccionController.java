package org.ServicioFrontEnd.controllers;

import org.ServicioFrontEnd.dto.DomainDTO.ColeccionDTO;
import org.ServicioFrontEnd.dto.DomainDTO.ColeccionAdminDTO;
import org.ServicioFrontEnd.dto.DomainDTO.CriterioDTO;
import org.ServicioFrontEnd.dto.DomainDTO.FuenteDTO;
import org.ServicioFrontEnd.services.AuxService;
import org.ServicioFrontEnd.services.ColeccionService;
import org.ServicioFrontEnd.services.FuenteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;



import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/coleccion")
//@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8001")
public class ColeccionController {

    private final ColeccionService coleccionService;
    private final FuenteService fuenteService;
    private final AuxService auxService;

    public ColeccionController(ColeccionService coleccionService, AuxService auxService, FuenteService fuenteService) {
        this.coleccionService = coleccionService;
        this.fuenteService = fuenteService;
        this.auxService = auxService;
    }

    @GetMapping("/nueva")
    public String nuevaColeccion(Model model) {
        // Obtener datos dinámicos
        List<String> consensos = List.of("MAYORIA_SIMPLE", "MULTIPLES_MENCIONES", "MAYORIA_ABSOLUTA");
        List<FuenteDTO> fuentes = fuenteService.obtenerFuentes().block();
        List<CriterioDTO> criterios = auxService.obtenerCriterios().block();

        model.addAttribute("coleccion", new ColeccionAdminDTO());
        model.addAttribute("consenso", consensos);
        model.addAttribute("fuentes", fuentes);
        model.addAttribute("criterios", criterios);

        return "admin/CrearColeccion";
    }

    @GetMapping({"/admin/editar/{id}"})
    @PreAuthorize("hasRole('ADMIN')")
    public String PanelAdmin(Model model, @PathVariable Long id) {
        // Obtener datos dinámicos
        List<String> consensos = List.of("MAYORIA_SIMPLE", "MULTIPLES_MENCIONES", "MAYORIA_ABSOLUTA");
        List<FuenteDTO> fuentes = fuenteService.obtenerFuentes().block();
        List<CriterioDTO> criterios = auxService.obtenerCriterios().block();
        ColeccionAdminDTO coleccion = coleccionService.obtenerColeccion(id).block();

        model.addAttribute("coleccion", coleccion);
        model.addAttribute("consenso", consensos);
        model.addAttribute("fuentes", fuentes);
        model.addAttribute("criterios", criterios);
        return "admin/EditarColeccion";
    }

    @PostMapping
   @PreAuthorize("hasRole('ADMIN') and hasAuthority('CREAR_COLECCION')")
    public String crearColeccion(@ModelAttribute ColeccionAdminDTO coleccionAdminDTO, RedirectAttributes redirectAttributes) {
        coleccionService.crearColeccion(coleccionAdminDTO).block();
        redirectAttributes.addFlashAttribute("mensaje", "Colección creada exitosamente");
        return "compartidas/PaginaPrincipal";
    }


    @GetMapping("/obtener-colecciones")
    public String fetchCollections(Model model){
        List<ColeccionDTO> colecciones = coleccionService.obtenerColecciones()
                .block();
        model.addAttribute("colecciones", colecciones);
        return "compartidas/NavegarColecciones";
    }

    @GetMapping("/obtener-coleccion/{id}")
    public String obtenerColeccion(@PathVariable Long id, Model model){
        ColeccionAdminDTO coleccion = coleccionService.obtenerColeccion(id).block();

        // Obtener datos dinámicos
        List<String> consensos = List.of("MAYORIA_SIMPLE", "MULTIPLES_MENCIONES", "MAYORIA_ABSOLUTA");
        List<FuenteDTO> fuentes = fuenteService.obtenerFuentes().block();
        List<CriterioDTO> criterios = auxService.obtenerCriterios().block();

        model.addAttribute("coleccion", coleccion);
        model.addAttribute("consenso", consensos);
        model.addAttribute("fuentes", fuentes);
        model.addAttribute("criterios", criterios);

        return "admin/EditarColeccion";
    }

   @PostMapping("/admin/actualizar/{id}")
   @PreAuthorize("hasRole('ADMIN')")
    public String editarColeccion(@PathVariable Long id,
                                  @ModelAttribute ColeccionAdminDTO coleccionAdminDTO,
                                  RedirectAttributes redirectAttributes) {
        try {
            coleccionAdminDTO.setId(id);
            coleccionService.editarColeccion(coleccionAdminDTO).block();
            redirectAttributes.addFlashAttribute("success", "Colección actualizada exitosamente");
            return "compartidas/PaginaPrincipal";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
            return "compartidas/NavegarColecciones";
        }
    }


    @PostMapping("admin/eliminar-coleccion/{id}")
   @PreAuthorize("hasRole('ADMIN')")
    public String eliminarColeccion(@PathVariable Long id){
        coleccionService.eliminarColeccion(id).block();
        return "redirect:/coleccion/obtener-colecciones"; //REDIRECT ver colecciones
    }


    @PostMapping("/coleccion/{idColeccion}/eliminar-fuente/{id_interno_fuente}")
    public String eliminarFuente(@PathVariable Long idColeccion, @PathVariable Long id_interno_fuente){
        coleccionService.eliminarFuente(idColeccion, id_interno_fuente).block();
        return "redirect:/coleccion/obtener-colecciones"; //REDIRECT ver colecciones
    }

    @PostMapping("/coleccion/{idColeccion}/agregar-fuente/{id_interno_fuente}")
    public String agregarFuente(@PathVariable Long idColeccion, @PathVariable Long id_interno_fuente){
        coleccionService.agregarFuente(idColeccion, id_interno_fuente).block();
        return "redirect:/coleccion/obtener-colecciones";
    }

    @PostMapping("/coleccion/{idColeccion}/consenso/{algoritmo_consenso}")
    public String cambiarConsenso(@PathVariable Long idColeccion, @PathVariable String algoritmo_consenso){
        coleccionService.cambiarConsenso(idColeccion, algoritmo_consenso).block();
        return "redirect:/coleccion/obtener-colecciones";
    }

}