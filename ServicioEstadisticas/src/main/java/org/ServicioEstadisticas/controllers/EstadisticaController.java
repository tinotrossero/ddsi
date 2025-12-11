package org.ServicioEstadisticas.controllers;

import org.ServicioEstadisticas.models.dtos.output.EstadisticasDTO;
import org.ServicioEstadisticas.services.ICsvExportService;
import org.ServicioEstadisticas.services.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:8050")
public class EstadisticaController {
    @Autowired
    IEstadisticaService estadisticaService;
    @Autowired
    private ICsvExportService csvExportService;


    @GetMapping("/estadisticas")
    public EstadisticasDTO obtenerEstadisticas(
            @RequestParam(required = false) String coleccion,
            @RequestParam(required = false) String categoria){
        return  this.estadisticaService.obtenerEstadisticas(coleccion, categoria);
    }


    @GetMapping(value = "/hechos.csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportarHechosCsv() {
        byte[] csv = csvExportService.exportarHechosCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=hechos.csv")
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .body(csv);
    }
}

