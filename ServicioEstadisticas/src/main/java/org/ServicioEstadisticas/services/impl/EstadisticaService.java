package org.ServicioEstadisticas.services.impl;


import org.ServicioEstadisticas.models.dtos.output.EstadisticasDTO;
import org.ServicioEstadisticas.models.repository.IHechoRepository;
import org.ServicioEstadisticas.services.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class EstadisticaService implements IEstadisticaService {
    @Autowired
    IHechoRepository hechoRepository;

    private final WebClient webClient;

    public EstadisticaService(WebClient.Builder webClientBuilder,
                              @Value("${agregador.service.url:http://localhost:8001}") String agregadorUrl) {
        this.webClient = webClientBuilder.baseUrl(agregadorUrl).build();
    }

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

        // Obtenemos el conteo de solicitudes de eliminación rechazadas (spam)
        Long solicitudesSpam = obtenerSolicitudesSpam();

        return EstadisticasDTO.builder()
                .provinciaMayorHechosColeccion(provinciaMayorColeccion)
                .categoriaMayorHechos(categoriaMayorHechos)
                .provinciaMayorHechosCategoria(provinciaMayorCategoria)
                .horaMayorHechosCategoria(horaMayorCategoria)
                .solicitudesEliminacionSpam(solicitudesSpam)
                .build();
    }

    private Long obtenerSolicitudesSpam() {
        try {
            return webClient
                    .get()
                    .uri("/estadisticas/solicitudes-spam")
                    .retrieve()
                    .bodyToMono(Long.class)
                    .block();
        } catch (Exception e) {
            // Si hay error, retornamos 0
            return 0L;
        }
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
