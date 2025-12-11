package org.ServicioDinamico.services.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.ServicioDinamico.exceptions.ForbiddenException;
import org.ServicioDinamico.models.dtos.input.ContenidoMultimediaDTO;
import org.ServicioDinamico.models.dtos.input.CreacionHechoInputDTO;
import org.ServicioDinamico.models.dtos.input.EdicionHechoInputDTO;
import org.ServicioDinamico.models.dtos.output.HechoOutputDTO;
import org.ServicioDinamico.models.entities.Hechos.*;
import org.ServicioDinamico.models.repository.IHechoHistorialRepository;
import org.ServicioDinamico.models.repository.IHechoRepository;
import org.ServicioDinamico.services.IHechoService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechosRepository;
//    @Autowired
//    private ICategoriaRepository categoriaRepository;
    @Autowired
    private IHechoHistorialRepository hechoHistorialRepository;
    @Autowired
    private GestorUsuariosService gestorUsuariosService;

    public void crearHecho(CreacionHechoInputDTO creacionHechoInputDTO, Long authenticatedUserId) {
        log.info(">>> HechoInputDto recibido: {}", creacionHechoInputDTO);
        log.info(">>> Titulo: {}", creacionHechoInputDTO.getTitulo());
        log.info(">>> CategoriaId: {}", creacionHechoInputDTO.getCategoria());
        log.info(">>> UserID: {}", authenticatedUserId);

        String titulo = creacionHechoInputDTO.getTitulo();
        String descrp = creacionHechoInputDTO.getDescripcion();
        Ubicacion ubicacion = new Ubicacion(creacionHechoInputDTO.getLatitud(), creacionHechoInputDTO.getLongitud());
        LocalDateTime fecha_del_hecho = Optional.ofNullable(creacionHechoInputDTO.getFechaDelHecho())
                .map(java.time.LocalDate::atStartOfDay)
                .orElse(LocalDateTime.now());

        List<ContenidoMultimedia> contenidosMultimedia =
                Optional.ofNullable(creacionHechoInputDTO.getContenidosMultimedia())
                        .orElse(Collections.emptyList())
                        .stream()
                        .map(this::mapperContenidoMultimedia)
                        .toList();

        // Use authenticated user's ID instead of DTO value for security
        Hecho hecho = new Hecho(titulo, descrp, creacionHechoInputDTO.getCategoria(),
                contenidosMultimedia, ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE,
                fecha_del_hecho, authenticatedUserId);

        // Assign random admin for validation
        log.info("Obteniendo administrador al azar desde ServicioGestorDeUsuarios...");
        Long adminId = gestorUsuariosService.obtenerAdminIdAlAzar().block();

        if (adminId == null) {
            log.warn("No se encontraron administradores disponibles - hecho guardado sin admin asignado");
        } else {
            log.info("Administrador asignado - ID: {}", adminId);
            hecho.setIdAdminExterno(adminId);
        }

        hechosRepository.save(hecho);
    }

    @Transactional
    public void editarHecho(EdicionHechoInputDTO edicionHechoInputDTO, Long authenticatedUserId) {
        int limite_dias_para_editar = 7;
        Hecho hecho = hechosRepository.findById(edicionHechoInputDTO.getId())
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));

        // AUTHORIZATION: Verify ownership - only the creator can edit their own hecho
        if (!hecho.getIdUsuario().equals(authenticatedUserId)) {
            throw new ForbiddenException("Solo se pueden editar hechos propios");
        }

        // Validar ventana de 7 días
        if (hecho.getFechaDeCarga().plusDays(limite_dias_para_editar).isAfter(LocalDateTime.now())) {

            // --- Guardar estado anterior en historial ---
            HechoHistorial historial = new HechoHistorial();
            historial.setHecho(hecho);
            historial.setTitulo(hecho.getTitulo());
            historial.setDescripcion(hecho.getDescripcion());
            historial.setFechaActualizacion(LocalDateTime.now());
            hechoHistorialRepository.save(historial);

            // --- Actualizar el hecho ---
            hecho.setTitulo(edicionHechoInputDTO.getTitulo());
            hecho.setDescripcion(edicionHechoInputDTO.getDescripcion());


            //SOLO SE DEBE ACTUALIZAR EL TITULO y/o DESCRIPCION


            // Al editar, el hecho debe volver a ser validado por un admin
            hecho.setValidado(false);
            hecho.setProcesado(false);
            hecho.setFechaActualizacion(LocalDateTime.now());

            hechosRepository.save(hecho);
        }
    }

    @Transactional
    public void editarHechoAdmin(EdicionHechoInputDTO edicionHechoInputDTO) {
        int limite_dias_para_editar = 7;
        Hecho hecho = hechosRepository.findById(edicionHechoInputDTO.getId())
            .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));

        // Validar ventana de 7 días
        if (hecho.getFechaDeCarga().plusDays(limite_dias_para_editar).isAfter(LocalDateTime.now())) {

            // --- Guardar estado anterior en historial ---
            HechoHistorial historial = new HechoHistorial();
            historial.setHecho(hecho);
            historial.setTitulo(hecho.getTitulo());
            historial.setDescripcion(hecho.getDescripcion());
            historial.setFechaActualizacion(LocalDateTime.now());
            hechoHistorialRepository.save(historial);

            // --- Actualizar el hecho ---
            hecho.setTitulo(edicionHechoInputDTO.getTitulo());
            hecho.setDescripcion(edicionHechoInputDTO.getDescripcion());


            //SOLO SE DEBE ACTUALIZAR EL TITULO y/o DESCRIPCION


            // Al editar, el hecho debe volver a ser validado por un admin
            hecho.setValidado(true);
            hecho.setProcesado(false);
            hecho.setFechaActualizacion(LocalDateTime.now());

            hechosRepository.save(hecho);
        }
    }

    @Override
    public void aprobarHecho(long hecho_id, Long authenticatedAdminId) {
        Hecho hecho = hechosRepository.findById(hecho_id)
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));


        if (hecho.getIdAdminExterno() == null) {
            log.warn("Hecho {} no tiene admin asignado, permitiendo aprobación", hecho_id);
        } else if (!hecho.getIdAdminExterno().equals(authenticatedAdminId)) {
            throw new ForbiddenException("Solo el administrador asignado puede aprobar este hecho");
        }

        log.info("Admin {} aprobando edicion hecho {}", authenticatedAdminId, hecho_id);
        hecho.setValidado(true);
        hechosRepository.save(hecho);
    }

    @Override
    public void rechazarHecho(long hecho_id, Long authenticatedAdminId) {
        Hecho hecho = hechosRepository.findById(hecho_id)
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));


        if (hecho.getIdAdminExterno() == null) {
            log.warn("Hecho {} no tiene admin asignado, permitiendo aprobación", hecho_id);
        } else if (!hecho.getIdAdminExterno().equals(authenticatedAdminId)) {
            throw new ForbiddenException("Solo el administrador asignado puede aprobar este hecho");
        }

        log.info("Admin {} rechazando edicion hecho {}", authenticatedAdminId, hecho_id);
        HechoHistorial historial = hechoHistorialRepository.findTopByHecho_IdOrderByFechaActualizacionDesc(hecho_id);
        if (historial != null) {
            hecho.setTitulo(historial.getTitulo());
            hecho.setDescripcion(historial.getDescripcion());
        }
        hecho.setValidado(true);
        hechosRepository.save(hecho);
    }

    private ContenidoMultimedia mapperContenidoMultimedia (ContenidoMultimediaDTO dto){
            ContenidoMultimedia contenidoMultimedia= new ContenidoMultimedia();

            contenidoMultimedia.setRuta(dto.getRuta());
            TipoMultimedia tipo = TipoMultimedia.valueOf(dto.getTipo().toUpperCase());
            contenidoMultimedia.setTipo(tipo);

            return contenidoMultimedia;
        }

        private ContenidoMultimediaDTO mappearCMDTO (ContenidoMultimedia contenidoMultimedia){
            ContenidoMultimediaDTO cmDTO = new ContenidoMultimediaDTO();

            cmDTO.setRuta(contenidoMultimedia.getRuta());
            cmDTO.setTipo(contenidoMultimedia.getTipo().toString());

            return cmDTO;
        }


        public HechoOutputDTO hechoToDTO(Hecho hecho){
            HechoOutputDTO dto = new HechoOutputDTO();
            dto.setId(hecho.getId());
            dto.setIdUsuario(hecho.getIdUsuario());
            dto.setTitulo(hecho.getTitulo());
            dto.setDescripcion(hecho.getDescripcion());

            dto.setCategoria(hecho.getCategoria());
            dto.setLatitud(hecho.getUbicacion().getLatitud());
            dto.setLongitud(hecho.getUbicacion().getLongitud());
            dto.setReferencia(hecho.getUbicacion().getReferencia());
            dto.setFechaDelHecho(hecho.getFechaDelHecho().toString());
            dto.setFechaDeCarga(hecho.getFechaDeCarga().toString());
            dto.setFechaDeActualizacion(hecho.getFechaActualizacion().toString());
            dto.setCmDTO(hecho.getContenidosMultimedia().stream().map(this::mappearCMDTO).collect(Collectors.toList()));
            dto.setIdUsuario(hecho.getIdUsuario());

            return dto;
        }

        public List<HechoOutputDTO> obtenerHechosPendientesDeValidacion(){
            return hechosRepository.buscarPendientesValidacion().stream().map(this::hechoToDTO).toList();
        }

        @Override
        public List<HechoOutputDTO> obtenerHechosPendientesDeValidacionPorAdmin(Long adminId) {
            log.info("Obteniendo hechos pendientes de validación para admin ID: {}", adminId);
            List<Hecho> hechos = hechosRepository.buscarPendientesValidacionPorAdmin(adminId);
            log.info("Se encontraron {} hechos pendientes", hechos.size());
            return hechos.stream().map(this::hechoToDTO).toList();
        }



    @Override
    public void eliminarHecho(Long hecho_id, Long authenticatedUserId, String userRole) {
        var hecho = hechosRepository.findById(hecho_id)
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));

        // AUTHORIZATION: Verify ownership (unless user is ADMIN)
        if (!"ADMIN".equals(userRole)) {
            if (!hecho.getIdUsuario().equals(authenticatedUserId)) {
                throw new ForbiddenException("Solo se pueden borrar hechos propios");
            }
        }

        hecho.setEliminado(true);
        hechosRepository.save(hecho);
    }




    @Override
    public List<HechoOutputDTO> devolverHechos() {

        // 1) Traer todos los hechos
        List<Hecho> todos = hechosRepository.buscarATodos();
        System.out.println(">>> TOTAL HECHOS EN BD (buscarATodos): " + todos.size());

        // 2) Loguear estado de 'procesado' de cada uno
        todos.forEach(h -> System.out.println(
                "   - Hecho ID=" + h.getId()
                        + " | titulo=" + h.getTitulo()
                        + " | procesado=" + h.getProcesado()
        ));

        todos.forEach(h -> System.out.println(
                "      cm count=" + (h.getContenidosMultimedia() == null ? 0 : h.getContenidosMultimedia().size())
                        + " | rutas=" + (h.getContenidosMultimedia() == null ? "[]" : h.getContenidosMultimedia().stream().map(ContenidoMultimedia::getRuta).toList())
        ));

        // 3) Filtrar no procesados
        List<Hecho> hechosNoProcesados = todos.stream()
                .filter(h -> h.getProcesado() == null || Boolean.FALSE.equals(h.getProcesado()))
                .toList();

        System.out.println(">>> CANTIDAD DE HECHOS NO PROCESADOS (según filtro): " + hechosNoProcesados.size());

        hechosNoProcesados.forEach(h ->
                System.out.println("   -> NO PROCESADO: ID=" + h.getId()
                        + " | titulo=" + h.getTitulo()
                        + " | procesado=" + h.getProcesado())
        );

        // 4) Marcar como procesados y guardar
        hechosNoProcesados.forEach(h -> {
            System.out.println("   -> MARCANDO COMO PROCESADO: ID=" + h.getId());
            h.setProcesado(true);
            hechosRepository.save(h);
        });

        // 5) Devolver DTOs
        List<HechoOutputDTO> dtos = hechosNoProcesados.stream()
                .map(this::hechoToDTO)
                .toList();

        System.out.println(">>> DEVUELVO " + dtos.size() + " HECHOS AL CONSUMIDOR");
        return dtos;
    }

    @Override
        public List<HechoOutputDTO> devolverHechosEditables(Long idUsuario){
            return hechosRepository.buscarHechosEditablesPorUsuario(idUsuario).stream().map(this::hechoToDTO).toList();
        }

        @Override
        public List<HechoOutputDTO> obtenerHechosDelUsuario(Long idUsuario) {
            return hechosRepository.buscarPorUsuario(idUsuario).stream().map(this::hechoToDTO).toList();
        }

        @Override
        @Transactional(readOnly = true)
        public HechoOutputDTO obtenerHechoPorId(Long id) {
            Hecho hecho = hechosRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));
            return hechoToDTO(hecho);
        }




}
