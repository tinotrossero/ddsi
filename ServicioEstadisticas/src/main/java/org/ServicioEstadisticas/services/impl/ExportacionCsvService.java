package org.ServicioEstadisticas.services.impl;

import org.ServicioEstadisticas.models.entities.ExportadorHechosCsv;
import org.ServicioEstadisticas.models.entities.Hecho;
import org.ServicioEstadisticas.models.repository.IHechoRepository;
import org.ServicioEstadisticas.services.ICsvExportService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ExportacionCsvService implements ICsvExportService {

    private final IHechoRepository hechoRepository;


    public ExportacionCsvService(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
    }

    @Override
    public byte[] exportarHechosCsv() {
        List<Hecho> hechos = hechoRepository.findAll();
        ExportadorHechosCsv escritorHechosCsv = new ExportadorHechosCsv();
        String csv = escritorHechosCsv.escribir(hechos);
        return csv.getBytes(StandardCharsets.UTF_8);
    }
}
