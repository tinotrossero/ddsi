package org.ServicioFrontEnd.controllers;

import org.ServicioFrontEnd.dto.DomainDTO.CategoriaDTO;
import org.ServicioFrontEnd.dto.DomainDTO.HechoDTO;
import org.ServicioFrontEnd.dto.DomainDTO.HechoDinamicoDTO;
import org.ServicioFrontEnd.dto.DomainDTO.PageResponse;
import org.ServicioFrontEnd.services.HechoService;
import org.ServicioFrontEnd.services.FileStorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpSession;

import org.springframework.format.annotation.DateTimeFormat; // Importación necesaria si usas LocalDate
import org.springframework.security.access.prepost.PreAuthorize;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechoController {

    private final HechoService hechoService;
    private final FileStorageService fileStorageService;
    private static final Logger logger = Logger.getLogger(HechoController.class.getName());
    private static final int PAGE_SIZE = 40;

    @PostMapping("/editar")
    @PreAuthorize("hasRole('CONTRIBUYENTE')")
    public String editarHecho(@RequestBody HechoDTO hechoDTO, RedirectAttributes redirectAttributes) {
        hechoService.editarHecho(hechoDTO).block();
        return "redirect:/hechos/mios";
    }

    @PostMapping("/aceptar-con-mod")
    @PreAuthorize("hasRole('ADMIN')")
    public String aceptarModificadoHecho(@RequestBody HechoDTO hechoDTO, RedirectAttributes redirectAttributes) {
        hechoService.editarHechoAdmin(hechoDTO).block();
        return "redirect:/solicitudes/navegar-solicitudes-edicion";
    }

    /**
     * Navegar hechos generales (sin colección)
     */
    @GetMapping("/navegar-hechos")
    public Mono<String> navegarHechos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false) String fuente,
            @RequestParam(required = false) String fechaDelHecho,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        final String cat = (categoria != null && categoria.isBlank()) ? null : categoria;
        final String prov = (provincia != null && provincia.isBlank()) ? null : provincia;
        final String fue = (fuente != null && fuente.isBlank()) ? null : fuente;

        // 1. Manejo y cálculo del rango de fecha
        String fechaDesde = null;
        String fechaHasta = null;

        if (fechaDelHecho != null && !fechaDelHecho.isBlank()) {
            fechaDesde = fechaDelHecho + "T00:00:00"; // Desde el inicio del día
            try {
                LocalDate fechaSeleccionada = LocalDate.parse(fechaDelHecho);
                fechaHasta = fechaDelHecho + "T23:59:59";
            } catch (Exception e) {
                System.err.println("Error al parsear la fecha: " + fechaDelHecho);
            }
        }

        // 2. Llamada al servicio con los filtros
        return hechoService.obtenerHechosPaginados(
                        cat,
                        null, null, // Sin filtro por fecha de reporte
                        fechaDesde,
                        fechaHasta,
                        prov,
                        fue,
                        page, PAGE_SIZE)
                .map(pageResponse -> {
                    model.addAttribute("page", pageResponse);
                    model.addAttribute("paginaUrl", "/hechos/navegar-hechos");
                   // model.addAttribute("modoNav", "IRRESTRICTA");
                    model.addAttribute("categoria", cat);
                    model.addAttribute("provincia", prov);
                    model.addAttribute("fuente",fue);
                    model.addAttribute("fechaDelHecho", fechaDelHecho); // Valor original para el input date
                    model.addAttribute("modoNav", null);
                    model.addAttribute("categoriasUnicas", hechoService.getCategoriasGuardadas());
                    model.addAttribute("provinciasUnicas", hechoService.getProvinciasGuardadas());
                    model.addAttribute("fuentesUnicas",hechoService.getFuentesGuardadas());
                    return "compartidas/NavegarHechos";
                });
    }

    /**
     * Navegar hechos de colección
     */
    @GetMapping("/coleccion/{coleccionId}")
    public Mono<String> navegarHechosColeccion(
            @PathVariable Long coleccionId,
            @RequestParam(defaultValue = "IRRESTRICTA") String modoNav,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false, name = "fuente") String fuente,
            @RequestParam(required = false) String fechaDelHecho,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        final String cat = (categoria != null && categoria.isBlank()) ? null : categoria;
        final String prov = (provincia != null && provincia.isBlank()) ? null : provincia;
        final String fue = (fuente != null && fuente.isBlank()) ? null : fuente;
        final String modo = (modoNav != null && modoNav.isBlank()) ? "IRRESTRICTA" : modoNav;

        logger.info(() -> String.format(
                "COLECCION filtros -> id=%d modo=%s cat=%s prov=%s fuente=%s fecha=%s page=%d",
                coleccionId, modo, cat, prov, fue, fechaDelHecho, page
        ));

        String fechaDesde = null;
        String fechaHasta = null;
        if (fechaDelHecho != null && !fechaDelHecho.isBlank()) {
            fechaDesde = fechaDelHecho + "T00:00:00";
            try {
                LocalDate.parse(fechaDelHecho);
                fechaHasta = fechaDelHecho + "T23:59:59";
            } catch (Exception e) {
                System.err.println("Error al parsear la fecha: " + fechaDelHecho);
            }
        }

        return hechoService.obtenerHechosDeColeccionPaginados(
                        coleccionId, modo, cat,
                        null, null,
                        fechaDesde, fechaHasta,
                        prov, fue,
                        page, PAGE_SIZE
                )
                .map(pageResponse -> {
                    model.addAttribute("page", pageResponse);
                    model.addAttribute("paginaUrl", "/hechos/coleccion/" + coleccionId);
                    model.addAttribute("coleccionId", coleccionId);
                    model.addAttribute("modoNav", modo);
                    model.addAttribute("categoria", cat);
                    model.addAttribute("provincia", prov);
                    model.addAttribute("fuente", fue);
                    model.addAttribute("fechaDelHecho", fechaDelHecho);
                    model.addAttribute("categoriasUnicas", hechoService.getCategoriasGuardadas());
                    model.addAttribute("provinciasUnicas", hechoService.getProvinciasGuardadas());
                    model.addAttribute("fuentesUnicas", hechoService.getFuentesGuardadas());
                    return "compartidas/NavegarHechos";
                });
    }

    /**
     * Ver hechos en mapa (todos)
     */
    @GetMapping("/hechos-en-mapa")
    public String showHechosEnMapa(
            @RequestParam(required = false) String categoria,
            // @RequestParam(required = false) String fuente,
            @RequestParam(required = false) String fechaAcontecimientoDesde,
            @RequestParam(required = false) String fechaAcontecimientoHasta,
            Model model) {

        Mono<List<HechoDTO>> hechosMono = hechoService.obtenerHechos(
                categoria,
                null, null, // Sin fecha de reporte
                fechaAcontecimientoDesde,
                fechaAcontecimientoHasta,
                null, // Sin provincia
                null
        );

        List<HechoDTO> hechos = hechosMono.onErrorReturn(Collections.emptyList()).block();
        model.addAttribute("hechos", hechos);

        model.addAttribute("categorias", hechoService.getCategoriasGuardadas());
        model.addAttribute("provincias", hechoService.getProvinciasGuardadas());
        model.addAttribute("fuentes", hechoService.getFuentesGuardadas());
        model.addAttribute("categoriasInfo", Map.of());

        return "compartidas/HechosEnMapa";
    }

    /**
     * Ver hechos de colección en mapa
     */
    @GetMapping("/coleccion/{coleccionId}/mapa")
    public String showHechosColeccionMapa(
            @PathVariable Long coleccionId,
            @RequestParam(defaultValue = "IRRESTRICTA") String modoNav,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fechaAcontecimientoDesde,
            @RequestParam(required = false) String fechaAcontecimientoHasta,
            Model model) {

        Mono<List<HechoDTO>> hechosMono = hechoService.obtenerHechosDeColeccion(
                coleccionId,
                modoNav,
                categoria,
                null, null, // Sin fecha de reporte
                fechaAcontecimientoDesde,
                fechaAcontecimientoHasta,
                null // Sin provincia
        );

        List<HechoDTO> hechos = hechosMono.onErrorReturn(Collections.emptyList()).block();
        model.addAttribute("hechos", hechos);
        model.addAttribute("coleccionId", coleccionId);
        model.addAttribute("modoNav", modoNav);

        model.addAttribute("categorias", hechoService.getCategoriasGuardadas());
        model.addAttribute("provincias", hechoService.getProvinciasGuardadas());
        model.addAttribute("categoriasInfo", Map.of());

        return "compartidas/HechosEnMapa";
    }

    // Visualizar detalle de un hecho
    @GetMapping("/{idHecho}")
    public String visualizarDetalleHecho(@PathVariable Long idHecho, Model model) {
        Mono<HechoDTO> hechoMono = hechoService.obtenerDetalleHecho(idHecho);
        HechoDTO hecho = hechoMono.onErrorReturn(new HechoDTO()).block();
        model.addAttribute("hecho", hecho);
        return "compartidas/HechoDetallado";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevoHecho(Model model) {

        model.addAttribute("hechoDTO", new HechoDTO());

        List<CategoriaDTO> categorias = hechoService
                .obtenerCategoriasDesdeBackend()
                .block();

        model.addAttribute("categorias", categorias);

        return "compartidas/SubirHecho";
    }

    @PostMapping
    public String crearHecho(@ModelAttribute HechoDinamicoDTO hechoDTO,
                             RedirectAttributes redirectAttributes) {
        try {
            hechoService.crearHecho(hechoDTO).block();
            redirectAttributes.addFlashAttribute("success", "Hecho creado exitosamente");
            return "redirect:/PaginaPrincipal";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/PaginaPrincipal";
        }
    }


    // Carga de fuentes CSV
    @GetMapping("/cargar-csv")
    public String mostrarFormularioCargaCSV() {
        return "admin/SubirFuenteEstatica";
    }

    @PostMapping("/cargar-csv")
    public String cargarCSV(@RequestParam("nombreFuente") String nombreFuente,
                            @RequestParam("archivoDataset") MultipartFile archivo,
                            RedirectAttributes redirectAttributes) {
        try {
            if (archivo.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Por favor selecciona un archivo");
                return "redirect:/hechos/cargar-csv";
            }

            String nombreArchivo = archivo.getOriginalFilename();
            if (nombreArchivo != null &&
                    !nombreArchivo.toLowerCase().endsWith(".csv") &&
                    !nombreArchivo.toLowerCase().endsWith(".xlsx") &&
                    !nombreArchivo.toLowerCase().endsWith(".json")) {
                redirectAttributes.addFlashAttribute("error",
                        "Formato de archivo no soportado. Use CSV, XLSX o JSON");
                return "redirect:/hechos/cargar-csv";
            }

            if (archivo.getSize() > 10 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute("error",
                        "El archivo es demasiado grande. Máximo 10MB permitido");
                return "redirect:/hechos/cargar-csv";
            }

           hechoService.persistirCSV(archivo).block();

            redirectAttributes.addFlashAttribute("success",
                    "Fuente persistida exitosamente.");

            hechoService.notificarAgregadorDeNuevaFuente(nombreArchivo).block();

            return "redirect:/hechos/navegar-hechos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al cargar la fuente: " + e.getMessage());
            return "redirect:/hechos/cargar-csv";
        }
    }

    @GetMapping("/mios")
    public String verHechosUsuario(Model model, HttpSession session) {

        // 1) Tomamos el userId de sesión de forma segura
        Object userIdAttr = session.getAttribute("userId");
        if (userIdAttr == null) {
            // Si no hay usuario en sesión, redirigimos (ajustá esto a tu flujo real)
            return "redirect:/login";
        }

        Long userId;
        if (userIdAttr instanceof Long) {
            userId = (Long) userIdAttr;
        } else if (userIdAttr instanceof Integer) {
            userId = ((Integer) userIdAttr).longValue();
        } else {
            userId = Long.valueOf(userIdAttr.toString());
        }

        // 2) Obtenemos los hechos del usuario de forma segura (sin null)
        List<HechoDTO> hechosUsuario = hechoService
                .obtenerHechosEditablesDelUsuario(userId)
                .blockOptional()
                .orElseGet(java.util.Collections::emptyList);
        

        // 3) Atributos para la vista
        model.addAttribute("hechos", hechosUsuario);
        model.addAttribute("totalHechos", hechosUsuario.size());

        // 4) Paginación básica: evitamos que totalPaginas sea null
        // Si todavía no tenés paginación implementada, usamos 1 página fija
        int paginaActual = 1;
        int totalPaginas = 1;

        model.addAttribute("paginaActual", paginaActual);
        model.addAttribute("totalPaginas", totalPaginas);

        return "contribuyentes/MisHechos";
    }


    private String extractUserIdFromJWT(String token) {
        // Elimina el prefijo "Bearer "
        String jwt = token.replace("Bearer ", "");
        // Decodifica el payload (parte central del JWT)
        String[] parts = jwt.split("\\.");
        if (parts.length == 3) {
            String payload = parts[1];
            // Decodifica Base64
            byte[] decodedBytes = java.util.Base64.getDecoder().decode(payload);
            String decodedPayload = new String(decodedBytes);
            // Extrae el claim "sub" (subject) que típicamente contiene el ID del usuario
            // Considera usar una librería como io.jsonwebtoken:jjwt para parsing más robusto
            return decodedPayload;
        }
        return null;
    }

    @GetMapping("editar/{id}")
    @PreAuthorize("hasRole('CONTRIBUYENTE')")
    public String verHechooDetalladoDinamica(@PathVariable Long id, Model model) {

        // 2) Obtenemos los hechos del usuario de forma segura (sin null)
        Mono<HechoDTO> hechoMono = hechoService
                .obtenerHechoDinamico(id);
        HechoDTO hechoDinamico = hechoMono.onErrorReturn(new HechoDTO()).block();
        hechoDinamico.setId(id);
        List<CategoriaDTO> categoriasDTO = hechoService
                .obtenerCategoriasDesdeBackend()
                .block();
        // 3) Atributos para la vista
        model.addAttribute("categorias",categoriasDTO);
        model.addAttribute("hecho", hechoDinamico);

        return "contribuyentes/EditarHecho";
    }

    @GetMapping("aceptar-con-mod/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String verHechooDetalladoDinamicaAdmin(@PathVariable Long id, Model model) {

        // 2) Obtenemos los hechos del usuario de forma segura (sin null)
        Mono<HechoDTO> hechoMono = hechoService
            .obtenerHechoDinamico(id);
        HechoDTO hechoDinamico = hechoMono.onErrorReturn(new HechoDTO()).block();
        hechoDinamico.setId(id);
        List<CategoriaDTO> categoriasDTO = hechoService
            .obtenerCategoriasDesdeBackend()
            .block();
        // 3) Atributos para la vista
        model.addAttribute("categorias",categoriasDTO);
        model.addAttribute("hecho", hechoDinamico);

        return "admin/AceptarConModificaciones";
    }

    @GetMapping("/importar-fuente")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioImportarFuente() {
        return "admin/SubirFuenteEstatica";
    }

    @PostMapping("/upload-multimedia")
    @ResponseBody
    public Map<String, String> uploadMultimedia(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileStorageService.saveFile(file);
            return Map.of(
                "success", "true",
                "url", fileUrl,
                "message", "Archivo subido exitosamente"
            );
        } catch (Exception e) {
            return Map.of(
                "success", "false",
                "message", "Error al subir archivo: " + e.getMessage()
            );
        }
    }

    @GetMapping("/descargar-archivo")
    @ResponseBody
    public Mono<ResponseEntity<byte[]>> descargarArchivo(
            @RequestParam("url") String fileUrl,
            @RequestParam(value = "nombre", required = false) String nombreBase
    ) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return Mono.just(ResponseEntity.badRequest().build());
        }

        if (fileUrl.startsWith("/uploads/")) {
            return Mono.fromCallable(() -> servirArchivoLocal(fileUrl, nombreBase))
                    .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_GATEWAY).build()));
        }

        String filename = construirNombreArchivo(fileUrl, nombreBase);
        URI uri = buildAbsoluteUri(fileUrl);

        return WebClient.create()
                .get()
                .uri(uri)
                .accept(MediaType.ALL)
                .retrieve()
                .toEntity(byte[].class)
                .map(response -> {
                    MediaType contentType = response.getHeaders().getContentType();
                    byte[] body = response.getBody() != null ? response.getBody() : new byte[0];

                    return ResponseEntity.ok()
                            .contentType(contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM)
                            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                            .body(body);
                })
                .onErrorResume(ex -> Mono.just(ResponseEntity.status(HttpStatus.BAD_GATEWAY).build()));
    }

    private ResponseEntity<byte[]> servirArchivoLocal(String fileUrl, String nombreBase) throws IOException {
        Path uploadPath = resolverRutaUploads();
        String relativeName = fileUrl.substring("/uploads/".length());
        Path filePath = uploadPath.resolve(relativeName);

        if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        byte[] data = Files.readAllBytes(filePath);
        MediaType mediaType = Files.probeContentType(filePath) != null ? MediaType.parseMediaType(Files.probeContentType(filePath)) : MediaType.APPLICATION_OCTET_STREAM;
        String filename = construirNombreArchivo(fileUrl, nombreBase);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(data);
    }

    private Path resolverRutaUploads() {
        String moduleDir = System.getProperty("user.dir");
        if (moduleDir.endsWith("2025-tpa-mi-no-grupo-07")) {
            return Paths.get(moduleDir, "ServicioFrontEnd/src/main/resources/static/uploads/");
        }
        return Paths.get(moduleDir, "src/main/resources/static/uploads/");
    }

    private URI buildAbsoluteUri(String fileUrl) {
        URI uri = UriComponentsBuilder.fromUriString(fileUrl).build(true).toUri();
        if (uri.isAbsolute()) {
            return uri;
        }

        String path = uri.getPath();
        return ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path(path != null ? path : fileUrl)
                .build(true)
                .toUri();
    }

    private String construirNombreArchivo(String fileUrl, String nombreBase) {
        String base = (nombreBase != null && !nombreBase.isBlank()) ? nombreBase : "archivo";

        String nombre = fileUrl;
        int lastSlash = nombre.lastIndexOf('/') + 1;
        if (lastSlash > 0 && lastSlash < nombre.length()) {
            nombre = nombre.substring(lastSlash);
        }

        int lastDot = nombre.lastIndexOf('.');
        String extension = lastDot >= 0 ? nombre.substring(lastDot) : "";

        return base + extension;
    }
}
