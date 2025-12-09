package org.ServicioFrontEnd.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ServicioFrontEnd.dto.DomainDTO.HechoDTO;

import org.ServicioFrontEnd.dto.DomainDTO.SolicitudEliminacionDTO;
import org.ServicioFrontEnd.services.HechoService;
import org.ServicioFrontEnd.services.SolicitudEdicionService;
import org.ServicioFrontEnd.services.SolicitudEliminacionService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reactor.core.publisher.Mono;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication; // Necesaria para el tipo de objeto

@Controller
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final HechoService hechoService;
    private final SolicitudEliminacionService solicitudEliminacionService;
    private final SolicitudEdicionService solicitudEdicionService;

    @GetMapping("/navegar-solicitudes-eliminacion")
    @PreAuthorize("hasRole('ADMIN')")
    public String navegarSolicitudes(Model model) {
        List<SolicitudEliminacionDTO> solicitudes = solicitudEliminacionService.obtenerSolicitudesPendientes().block();
        model.addAttribute("solicitudes", solicitudes != null ? solicitudes : List.of());
        return "admin/SolicitudesPendientes";
    }

    @GetMapping("/navegar-solicitudes-edicion")
    @PreAuthorize("hasRole('ADMIN')")
    public String navegarSolicitudesEdicion(Model model) {

        List<HechoDTO> solicitudes = solicitudEdicionService.obtenerSolicitudesPendientes().block();
        model.addAttribute("solicitudes", solicitudes != null ? solicitudes : List.of());
        return "admin/SolicitudesEdicionPendientes";
    }

    @GetMapping("/{idHecho}")
    public Mono<String> visualizarFormularioEliminacion(@PathVariable Long idHecho, Model model) {

        Mono<HechoDTO> hechoMono = hechoService.obtenerDetalleHecho(idHecho);

        return hechoMono.map(hecho -> {
            if (!model.containsAttribute("solicitudForm")) {
                model.addAttribute("solicitudForm", new SolicitudEliminacionDTO());
            }

            model.addAttribute("hecho", hecho);

            // TODO setear usuario
            model.addAttribute("usuarioActual", null);

            return "contribuyentes/SolicitarEliminacion";
        }).onErrorReturn("error/404");
    }

    /**
     * Procesa el envío del formulario de solicitud de eliminación. Protegido por rol.
     * URL: /solicitudes/eliminacion/{id}
     */
    //@PreAuthorize("hasRole('CONTRIBUYENTE')")
    @PostMapping("/eliminacion/{id}")
    public String procesarSolicitudEliminacion(
            @PathVariable("id") Long hechoId,
            @Valid @ModelAttribute("solicitudForm") SolicitudEliminacionDTO solicitudForm,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        // 1. Manejo de Errores de Validación (Size min 500, NotBlank)
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.solicitudForm", result);
            redirectAttributes.addFlashAttribute("solicitudForm", solicitudForm);

            return "redirect:/solicitudes/" + hechoId;
        }

        // 2. Procesar y Guardar la solicitud (Lógica de negocio)



        solicitudForm.setIdHecho(hechoId);

        String nombreUsuario = "ANÓNIMO";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated() && !(authentication.getPrincipal() instanceof String && authentication.getPrincipal().equals("anonymousUser"))) {
            // El principal es generalmente el nombre de usuario (String) o un objeto UserDetails
            nombreUsuario = authentication.getName();
        }

        //HARDCODEO POR AHORA
        //String nombreUsuario = "USUARIO_PLACEHOLDER"; // TODO: Obtener del contexto de seguridad

        try {
            // PASO CLAVE: Obtener el HechoDTO para conseguir el título.
            // Usamos block() porque no podemos usar Mono/Flux en un método @PostMapping simple
            // que redirige (a menos que usemos WebFlux completamente).
            HechoDTO hecho = hechoService.obtenerDetalleHecho(hechoId).block();

            if (hecho == null) {
                redirectAttributes.addFlashAttribute("mensajeError", "Error: Hecho no encontrado.");
                return "redirect:/solicitudes/" + hechoId;
            }

            // AGREGAR EL NOMBRE DEL HECHO
            solicitudForm.setTituloHecho(hecho.getTitulo());

            // setear usuario
            solicitudForm.setNombreUsuario(nombreUsuario);

            // Llamada al servicio
            solicitudEliminacionService.enviarSolicitud(solicitudForm).block(); // Usamos block() para esperar la respuesta

            // 3. Éxito
            redirectAttributes.addFlashAttribute("mensajeExito", "Solicitud de eliminación enviada con éxito.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solicitud rechazada");
        } catch (Exception e) {
            // Capturamos cualquier error, incluyendo posibles errores de WebClient/block()
            redirectAttributes.addFlashAttribute("mensajeError", "Solicitud rechazada");
        }


        return "redirect:/solicitudes/" + hechoId;
    }


    /// ADMIN
    // --- ADMIN: ACEPTAR / RECHAZAR SOLICITUD DE ELIMINACIÓN ---

    @PostMapping("/eliminacion/{id}/aceptar")
    @PreAuthorize("hasRole('ADMIN')")
    public String aceptarSolicitudEliminacion(@PathVariable("id") Long solicitudId,
                                              RedirectAttributes redirectAttributes) {

        try {
            // Llamás al backend para aceptar la solicitud
            solicitudEliminacionService.aceptarSolicitudEliminacion(solicitudId).block();

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La solicitud de eliminación #" + solicitudId + " fue aceptada y el hecho se eliminó correctamente."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error al aceptar la solicitud #" + solicitudId + ": " + e.getMessage()
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error interno al aceptar la solicitud #" + solicitudId
            );
        }

        return "redirect:/solicitudes/navegar-solicitudes-eliminacion";
    }

    @PostMapping("/eliminacion/{id}/rechazar")
    @PreAuthorize("hasRole('ADMIN')")
    public String rechazarSolicitudEliminacion(@PathVariable("id") Long solicitudId,
                                               RedirectAttributes redirectAttributes) {

        try {
            // Llamás al backend para rechazar la solicitud
            solicitudEliminacionService.rechazarSolicitudEliminacion(solicitudId).block();

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La solicitud de eliminación #" + solicitudId + " fue rechazada."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error al rechazar la solicitud #" + solicitudId + ": " + e.getMessage()
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error interno al rechazar la solicitud #" + solicitudId
            );
        }

        return "redirect:/solicitudes/navegar-solicitudes-eliminacion";
    }





    //ACEPTAR Y RECHAZAR EDICION
    @PostMapping("/edicion/{id}/aceptar")
    @PreAuthorize("hasRole('ADMIN')")
    public String aceptarSolicitudEdicion(@PathVariable("id") Long hechoId,
                                          RedirectAttributes redirectAttributes) {

        try {
            // Llamás al backend para aprobar la edición del hecho
            solicitudEdicionService.aceptarSolicitudEdicion(hechoId).block();

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La edición del hecho #" + hechoId + " fue aprobada correctamente."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error al aprobar la edición del hecho #" + hechoId + ": " + e.getMessage()
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error interno al aprobar la edición del hecho #" + hechoId
            );
        }

        return "redirect:/solicitudes/navegar-solicitudes-edicion";
    }

    @PostMapping("/edicion/{id}/rechazar")
    @PreAuthorize("hasRole('ADMIN')")
    public String rechazarSolicitudEdicion(@PathVariable("id") Long hechoId,
                                           RedirectAttributes redirectAttributes) {

        try {
            // Llamás al backend para rechazar la edición del hecho
            solicitudEdicionService.rechazarSolicitudEdicion(hechoId).block();

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La edición del hecho #" + hechoId + " fue rechazada."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error al rechazar la edición del hecho #" + hechoId + ": " + e.getMessage()
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "Error interno al rechazar la edición del hecho #" + hechoId
            );
        }

        return "redirect:/solicitudes/navegar-solicitudes-edicion";
    }
}
