package org.ServicioEstadisticas.services;

import org.ServicioEstadisticas.models.dtos.output.EstadisticasDTO;


public interface IEstadisticaService {
    EstadisticasDTO obtenerEstadisticas(String coleccion, String categoria);
    String obtenerProvinciaConMasHechos(String coleccion);
    String obtenerCategoriaConMasHechos();
    String obtenerProvinciaConMasHechosPorCategoria(String categoria);
    Integer obtenerHoraConMasHechosPorCategoria(String categoria);
}
