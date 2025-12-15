package org.Agregador.controllers;

import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.repository.ISolicitudEliminacionRepository;
import org.Agregador.services.IAServiceEstadisticas;
import org.Agregador.services.ISpamStatsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
@CrossOrigin(origins = "http://localhost:8001")
public class EstadisticasController {

    private final IAServiceEstadisticas aServiceEstadisticas;
    private final ISpamStatsService spamStatsService;

    public EstadisticasController(IAServiceEstadisticas aServiceEstadisticas,
                                  ISpamStatsService spamStatsService) {
        this.aServiceEstadisticas = aServiceEstadisticas;
        this.spamStatsService = spamStatsService;
    }

    @GetMapping("/hechos")
    public List<HechoOutputDTO> obtenerHechos() {
        return aServiceEstadisticas.obtenerTodosLosHechos();
    }

    @GetMapping("/solicitudes-spam")
    public Long obtenerSolicitudesSpam() {
        return spamStatsService.getRejectedBySpamCount();
    }
}