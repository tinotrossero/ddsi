package org.ServicioEstadisticas.services;

public interface ICsvExportService {
    /**
     * Exporta todos los Hechos en formato CSV, listo para descargar.
     * @return contenido CSV como arreglo de bytes (UTF-8)
     */
    byte[] exportarHechosCsv();
}
