package org.ServicioFrontEnd.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.ServicioFrontEnd.dto.DomainDTO.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class HechoService {

    private final WebClient agregadorWebClient;
    private final WebClient dinamicoWebClient;
    private final WebClient estaticoWebClient;
    private final GetTokenService  getTokenService = new  GetTokenService();
    private final Set<String> categoriasGuardadas = Collections.synchronizedSet(new java.util.HashSet<>());
    private final Set<String> fuentesGuardadas = Collections.synchronizedSet(new java.util.HashSet<>());

    @Getter
    private final Set<String> provinciasGuardadas;

    public HechoService(WebClient.Builder webClientBuilder) {
        this.agregadorWebClient = webClientBuilder.baseUrl("http://localhost:8001").build();
        this.dinamicoWebClient = webClientBuilder.baseUrl("http://localhost:8030").build();
        this.estaticoWebClient = webClientBuilder.baseUrl("http://localhost:8020").build();
        this.provinciasGuardadas = Set.of("Ciudad Autónoma de Buenos Aires", "Buenos Aires", "Córdoba", "Santa Fe", "Mendoza", "San Juan", "San Luis", "La Rioja", "Jujuy", "Salta", "Tucumán", "Catamarca", "La Pampa", "Río Negro", "Chubut", "Santa Cruz", "Tierra del Fuego, Antártida e Islas del Atlántico Sur", "Santiago del Estero", "Formosa", "Chaco", "Corrientes", "Misiones", "Entre Ríos", "Neuquén", "Desconocida");
    }

    private String getAccessToken() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            String token = (String) request.getSession().getAttribute("accessToken");
            return token != null ? token : "";
        } catch (Exception e) {
            return "";
        }
    }

    private void actualizarListasLocales(List<HechoDTO> hechos) {
        if (hechos == null || hechos.isEmpty()) return;

        hechos.stream()
                .map(HechoDTO::getCategoria)
                .filter(c -> c != null && !c.isBlank())
                // 💡 Asegurar que las categorías guardadas estén en MAYÚSCULAS
                .map(String::toUpperCase)
                .forEach(categoriasGuardadas::add);

        hechos.stream()
                .map(HechoDTO::getFuente)
                .filter(c -> c != null && !c.isBlank())
                .forEach(fuentesGuardadas::add);
//        refreshCategorias();
//        refreshFuentes();
    }
    public void refresh(){
        refreshFuentes();
        refreshCategorias();
    }
    private void refreshCategorias() {
        List<CategoriaDTO> categoriaDTOS = obtenerCategoriasDesdeBackend().block();
        categoriaDTOS.stream().map(CategoriaDTO::getTipo).forEach(categoriasGuardadas::add);
    }
    private void refreshFuentes() {
        List<FuenteDTO> fuenteDTOS = obtenerFuentesDesdeBackend().block();
        fuenteDTOS.stream().map(FuenteDTO::getNombre).forEach(fuentesGuardadas::add);
    }

    public Set<String> getCategoriasGuardadas() {
        return categoriasGuardadas.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }

    public Set<String> getFuentesGuardadas() {
        return fuentesGuardadas.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
    }


    public Mono<List<CategoriaDTO>> obtenerCategoriasDesdeBackend() {
        return agregadorWebClient
                .get()
                .uri("/api/publico/categorias")
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<CategoriaDTO>>() {})
                .onErrorReturn(List.of());
    }
    public Mono<List<FuenteDTO>> obtenerFuentesDesdeBackend() {
        return agregadorWebClient
                .get()
                .uri("/api/publico/fuentes")
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<FuenteDTO>>() {})
                .onErrorReturn(List.of());
    }

    // Crear hecho - usa DINAMICO (8030)
    public Mono<Void> crearHecho(HechoDinamicoDTO hechoDTO) {
        return dinamicoWebClient
                .post()
                .uri("/hecho")
                .header("Authorization", "Bearer " + getAccessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(hechoDTO)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<HechoDTO> obtenerDetalleHecho(Long idHecho) {
        return agregadorWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/publico/hechos/{identificador}")
                        .build(idHecho)
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                .bodyToMono(HechoDTO.class);
    }
    public Mono<Void> persistirCSV(MultipartFile archivo) {
        try {
        return estaticoWebClient
                        .post()
                        .uri("/fuente")
                        .header("Authorization", "Bearer " + getAccessToken())
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData("file", archivo.getResource()))
                        .retrieve()
                        .bodyToMono(Void.class);
        } catch (Exception e) {
            return Mono.error(e);
        }
    }

public Mono<Void> notificarAgregadorDeNuevaFuente(String nombreFuente) {
        return agregadorWebClient
                        .post()
                        .uri("/fuentes/notificar-nueva-fuente")
                        .header("Authorization", "Bearer " + getAccessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(nombreFuente)
                        .retrieve()
                        .bodyToMono(Void.class);
}
    /**
     * Hechos generales paginados (General)
     */
    public Mono<PageResponse<HechoDTO>> obtenerHechosPaginados(
            String categoria,
            String fechaReporteDesde,
            String fechaReporteHasta,
            String fechaAcontecimientoDesde,
            String fechaAcontecimientoHasta,
            String provincia,
            String fuente,
            int page,
            int size
    ) {
        // 💡 Normalización a mayúsculas y trim() para los filtros antes del WebClient
        final String normalizedCategoria = (categoria != null) ? categoria.trim().toUpperCase() : null;
        final String normalizedProvincia = (provincia != null) ? provincia.trim().toUpperCase() : null;
        final String normalizedFuente = (fuente != null) ? fuente.trim().toUpperCase() : null;

        return agregadorWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/publico/hechos")
                        .queryParamIfPresent("modoNav", Optional.ofNullable("IRRESTRICTA"))
                        .queryParamIfPresent("categoria", Optional.ofNullable(normalizedCategoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(fechaReporteDesde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(fechaReporteHasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(fechaAcontecimientoDesde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(fechaAcontecimientoHasta))
                        .queryParamIfPresent("provincia", Optional.ofNullable(normalizedProvincia))
                        .queryParamIfPresent("fuente", Optional.ofNullable(normalizedFuente))
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build()
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<HechoDTO>>() {})
                .doOnNext(pr -> actualizarListasLocales(pr.getContent()))
                .onErrorReturn(new PageResponse<>(Collections.emptyList(), page, size, 0L));
    }

    /**
     * Hechos de UNA coleccion paginados
     */
    public Mono<PageResponse<HechoDTO>> obtenerHechosDeColeccionPaginados(
            Long idColeccion,
            String modoNavegacion,
            String categoria,
            String fechaReporteDesde,
            String fechaReporteHasta,
            String fechaAcontecimientoDesde,
            String fechaAcontecimientoHasta,
            String provincia,
            String fuente,
            int page,
            int size
    ) {
        // 💡 Normalización a mayúsculas y trim() para los filtros antes del WebClient
        final String normalizedCategoria = (categoria != null) ? categoria.trim().toUpperCase() : null;
        final String normalizedProvincia = (provincia != null) ? provincia.trim().toUpperCase() : null;
        final String normalizedFuente = (fuente != null) ? fuente.trim().toUpperCase() : null;
        String modoParaBackend = modoNavegacion;

        return agregadorWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/publico/colecciones/{identificador}/hechos")
                        .queryParamIfPresent("modoNav", Optional.ofNullable(modoParaBackend))
                        .queryParamIfPresent("categoria", Optional.ofNullable(normalizedCategoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(fechaReporteDesde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(fechaReporteHasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(fechaAcontecimientoDesde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(fechaAcontecimientoHasta))
                        .queryParamIfPresent("provincia", Optional.ofNullable(normalizedProvincia))
                        .queryParamIfPresent("fuente", Optional.ofNullable(normalizedFuente))
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build(idColeccion)
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<HechoDTO>>() {})
                .doOnNext(pr -> actualizarListasLocales(pr.getContent()))
                .onErrorReturn(new PageResponse<>(Collections.emptyList(), page, size, 0L));
    }


    /**
     * Obtener Hechos sin paginar para el mapa (General)
     */
    public Mono<List<HechoDTO>> obtenerHechos(
            String categoria,
            String fechaReporteDesde,
            String fechaReporteHasta,
            String fechaAcontecimientoDesde,
            String fechaAcontecimientoHasta,
            String provincia,
            String fuente
    ) {
        final Integer PAGE_NUMBER = 0;
        final Integer PAGE_SIZE = 200;

        // 💡 Normalización a mayúsculas y trim()
        final String normalizedCategoria = (categoria != null) ? categoria.trim().toUpperCase() : null;
        final String normalizedProvincia = (provincia != null) ? provincia.trim().toUpperCase() : null;
        final String normalizedFuente = (fuente != null) ? fuente.trim().toUpperCase() : null;

        return agregadorWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/publico/hechos")
                        .queryParam("page", PAGE_NUMBER)
                        .queryParam("size", PAGE_SIZE)
                        .queryParamIfPresent("categoria", Optional.ofNullable(normalizedCategoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(fechaReporteDesde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(fechaReporteHasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(fechaAcontecimientoDesde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(fechaAcontecimientoHasta))
                        .queryParamIfPresent("provincia", Optional.ofNullable(normalizedProvincia))
                        .queryParamIfPresent("fuente", Optional.ofNullable(normalizedFuente))
                        .build()
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<HechoDTO>>() {})
                .map(PageResponse::getContent)
                .doOnNext(this::actualizarListasLocales)
                .onErrorReturn(Collections.emptyList());
    }

    /**
     * Obtener Hechos sin paginar para el mapa (Colección)
     */
    public Mono<List<HechoDTO>> obtenerHechosDeColeccion(
            Long idColeccion,
            String modoNavegacion,
            String categoria,
            String fechaReporteDesde,
            String fechaReporteHasta,
            String fechaAcontecimientoDesde,
            String fechaAcontecimientoHasta,
            String provincia
    ) {
        // 📢 FIX: Definir paginación grande para el mapa
        final Integer PAGE_NUMBER = 0;
        final Integer PAGE_SIZE = 200; // Aumentamos el tamaño para asegurarnos de traer todos los hechos.

        final String normalizedCategoria = (categoria != null) ? categoria.trim().toUpperCase() : null;
        final String normalizedProvincia = (provincia != null) ? provincia.trim().toUpperCase() : null;

        return agregadorWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/publico/colecciones/{identificador}/hechos")
                        .queryParamIfPresent("modoNav", Optional.ofNullable(modoNavegacion))
                        .queryParamIfPresent("categoria", Optional.ofNullable(normalizedCategoria))
                        .queryParamIfPresent("fecha_reporte_desde", Optional.ofNullable(fechaReporteDesde))
                        .queryParamIfPresent("fecha_reporte_hasta", Optional.ofNullable(fechaReporteHasta))
                        .queryParamIfPresent("fecha_acontecimiento_desde", Optional.ofNullable(fechaAcontecimientoDesde))
                        .queryParamIfPresent("fecha_acontecimiento_hasta", Optional.ofNullable(fechaAcontecimientoHasta))
                        .queryParamIfPresent("provincia", Optional.ofNullable(normalizedProvincia))
                        // 📢 FIX: Añadir parámetros de paginación
                        .queryParam("page", PAGE_NUMBER)
                        .queryParam("size", PAGE_SIZE)
                        .build(idColeccion)
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                // 📢 FIX CRÍTICO: Esperar PageResponse y luego mapear a Content
                .bodyToMono(new ParameterizedTypeReference<PageResponse<HechoDTO>>() {})
                .map(PageResponse::getContent)
                .doOnNext(this::actualizarListasLocales)
                .onErrorReturn(Collections.emptyList());
    }

    /**
     * Obtener los 3 hechos más pedidos
     */

    public Mono<List<HechoDTO>> obtenerTop3Hechos() {
        return agregadorWebClient
                .get()
                .uri("/api/publico/hechos/top")
                .header("Authorization", "Bearer " + getAccessToken())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<HechoDTO>>() {})
                .doOnNext(this::actualizarListasLocales)
                .onErrorReturn(Collections.emptyList());
    }


    public Mono<List<HechoDTO>> obtenerHechosEditablesDelUsuario(Long userId) {
        return dinamicoWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/hechos/usuario/{userId}")
                        .build(userId)
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<HechoDTO>>() {})
                .doOnNext(this::actualizarListasLocales)
                .onErrorReturn(Collections.emptyList());
    }

    public Mono<HechoDTO> obtenerHechoDinamico(Long id) {
        return dinamicoWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/hecho/{id}")
                        .build(id)
                )
                .header("Authorization", "Bearer " + getAccessToken())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<HechoDTO>() {})
                .onErrorReturn(new HechoDTO());
    }


    public Mono<Void> editarHecho(HechoDTO hecho){
        return dinamicoWebClient
                .method(HttpMethod.PUT)
                .uri("/hecho/editar")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(hecho)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> editarHechoAdmin(HechoDTO hecho){
        return dinamicoWebClient
            .method(HttpMethod.PUT)
            .uri("/hecho/editar-admin")
            .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(hecho)
            .retrieve()
            .bodyToMono(Void.class);
    }
}