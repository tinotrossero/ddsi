package org.ServicioEstadisticas.controllers;

import org.ServicioEstadisticas.services.ICsvExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "http://localhost:8050")
public class ExportacionCsvController {

    @Autowired
    private ICsvExportService csvExportService;

    @GetMapping(value = "/hechos.csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportarHechosCsv() {
        byte[] csv = csvExportService.exportarHechosCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=hechos.csv")
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .body(csv);
    }
}
