package org.ServicioEstadisticas.services.impl;


import org.ServicioEstadisticas.models.dtos.output.EstadisticasDTO;
import org.ServicioEstadisticas.models.repository.IHechoRepository;
import org.ServicioEstadisticas.services.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadisticaService implements IEstadisticaService {
    @Autowired
    IHechoRepository hechoRepository;

    @Override
    public EstadisticasDTO obtenerEstadisticas(String coleccion, String categoria) {

        // Siempre obtenemos la categoría con mayor cantidad de hechos
        String categoriaMayorHechos = obtenerCategoriaConMasHechos();

        // Solo obtenemos la provincia mayor de colección si se pasó el parámetro colección
        String provinciaMayorColeccion = (coleccion != null)
            ? obtenerProvinciaConMasHechos(coleccion)
            : null;

        // Solo obtenemos la provincia mayor y hora mayor de categoría si se pasó el parámetro categoría
        String provinciaMayorCategoria = (categoria != null)
            ? obtenerProvinciaConMasHechosPorCategoria(categoria)
            : null;
        Integer horaMayorCategoria = (categoria != null)
            ? obtenerHoraConMasHechosPorCategoria(categoria)
            : null;

        return EstadisticasDTO.builder()
                .provinciaMayorHechosColeccion(provinciaMayorColeccion)
                .categoriaMayorHechos(categoriaMayorHechos)
                .provinciaMayorHechosCategoria(provinciaMayorCategoria)
                .horaMayorHechosCategoria(horaMayorCategoria)
                .solicitudesEliminacionSpam(null)
                .build();
    }

    @Override
    public String obtenerProvinciaConMasHechos(String coleccion) {
        return hechoRepository.obtenerProvinciaConMasHechos(coleccion);
    }
    @Override
    public String obtenerCategoriaConMasHechos(){
        return hechoRepository.obtenerCategoriaConMasHechos();
    }
    @Override
    public String obtenerProvinciaConMasHechosPorCategoria(String categoria){
        return hechoRepository.obtenerProvinciaConMasHechosPorCategoria(categoria);
    }

    @Override
    public Integer obtenerHoraConMasHechosPorCategoria(String categoria){
         return hechoRepository.obtenerHoraConMasHechosPorCategoria(categoria);
    }

}
