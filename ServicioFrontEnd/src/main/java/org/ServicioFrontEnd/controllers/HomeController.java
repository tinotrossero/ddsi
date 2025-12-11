package org.ServicioFrontEnd.controllers;


import lombok.RequiredArgsConstructor;
import org.ServicioFrontEnd.dto.DomainDTO.ColeccionDTO;
import org.ServicioFrontEnd.dto.DomainDTO.EstadisticasDTO;
import org.ServicioFrontEnd.dto.DomainDTO.HechoDTO;
import org.ServicioFrontEnd.services.ColeccionService;
import org.ServicioFrontEnd.services.EstadisticasService;
import org.ServicioFrontEnd.services.HechoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import java.util.Collections;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final HechoService hechoService;
    private final ColeccionService coleccionService;
    private final EstadisticasService estadisticasService;

    @GetMapping({"/PaginaPrincipal"})
    public String paginaPrincipal() {
        // Renderiza templates/compartidas/PaginaPrincipal.html
        hechoService.refresh();
        return "compartidas/PaginaPrincipal";
    }

    @GetMapping({"/", "/Index"})
    public String index(Model model) {
        // Obtener top 3 hechos - EXACTAMENTE como en HechoController
        List<HechoDTO> topHechos = hechoService.obtenerTop3Hechos()
                .onErrorReturn(Collections.emptyList())
                .block();

        // Obtener colección destacada - EXACTAMENTE como en ColeccionController
        ColeccionDTO topColeccion = coleccionService.obtenerColeccionConMasHechos()
                .onErrorReturn(new ColeccionDTO())
                .block();

        // Asegurar que no sean null - CRÍTICO
        if (topHechos == null) {
            topHechos = Collections.emptyList();
        }
        if (topColeccion == null) {
            topColeccion = new ColeccionDTO();
        }

        // Agregar al modelo - igual que en otros controladores
        model.addAttribute("topHechos", topHechos);
        model.addAttribute("topColeccion", topColeccion);

        return "compartidas/Index";
    }


    @GetMapping({"/Legal"})
    public String legal() {
        // Renderiza templates/compartidas/Index.html
        return "compartidas/InfoLegalPrivacidad";
    }

    @GetMapping("/admin/estadisticas")
    @PreAuthorize("hasRole('ADMIN')")
    public String verEstadisticas(
            @RequestParam(required = false) String coleccion,
            @RequestParam(required = false) String categoria,
            Model model) {

        EstadisticasDTO estadisticas = estadisticasService.obtenerEstadisticas(coleccion, categoria)
                .onErrorReturn(new EstadisticasDTO())
                .block();

        if (estadisticas == null) {
            estadisticas = new EstadisticasDTO();
        }

        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("coleccion", coleccion);
        model.addAttribute("categoria", categoria);

        return "admin/Estadisticas";
    }

}
