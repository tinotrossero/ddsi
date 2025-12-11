package org.Agregador.services.impl;

import org.Agregador.DetectorSpam.IDetectorDeSpam;
import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.TipoFuente;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.entities.SolicitudDeEliminacion.TipoEstado;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.models.repository.ISolicitudEliminacionRepository;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.ISpamStatsService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

@Service
public class AServiceSolicitudEliminacion implements IAServiceSolicitudEliminacion {

    private final AServiceDinamica aServiceDinamica;
    public ISolicitudEliminacionRepository solicitudEliminacionRepository;
    public IHechoRepository hechoRepository;
    private final IDetectorDeSpam detectorDeSpam;
    private final AServiceEstatica aServiceEstatica;
    private final AServiceProxy aServiceProxy;
    private final AServiceGestorUsuarios aServiceGestorUsuarios;
    private ISpamStatsService spamStatsService;

    public AServiceSolicitudEliminacion(ISolicitudEliminacionRepository solicitudEliminacionRepository,
                                        IHechoRepository hechoRepository, IDetectorDeSpam detectorDeSpam, AServiceDinamica aServiceDinamica,
                                        AServiceEstatica aServiceEstatica, AServiceProxy aServiceProxy, AServiceGestorUsuarios aServiceGestorUsuarios, ISpamStatsService spamStatsService) {
        this.hechoRepository = hechoRepository;
        this.detectorDeSpam = detectorDeSpam;
        this.solicitudEliminacionRepository = solicitudEliminacionRepository;
        this.aServiceDinamica = aServiceDinamica;
        this.aServiceEstatica = aServiceEstatica;
        this.aServiceProxy = aServiceProxy;
        this.aServiceGestorUsuarios = aServiceGestorUsuarios;
        this.spamStatsService = spamStatsService;
    }


    private static final Logger logger = Logger.getLogger(AServiceSolicitudEliminacion.class.getName());

    @Override
    public void recibirSolicitud(SolicitudInputDTO solicitudInputDTO){
        logger.info("Llegó solicitud de eliminación para hecho ID: " + solicitudInputDTO.getIdHecho());

        //VERIFICO SPAM. SI ES SPAM SE RECHAZA LA SOLICITUD (NO SE GUARDA)
        if (detectorDeSpam.esSpam(solicitudInputDTO.getDescripcion())) {
            logger.warning("Solicitud rechazada - detectada como SPAM");
            spamStatsService.incrementRejectedBySpam();
            return;
        }

        logger.info("Creando solicitud de eliminación...");
        SolicitudDeEliminacion solicitud = new SolicitudDeEliminacion(solicitudInputDTO.getIdHecho(),
                solicitudInputDTO.getDescripcion(),solicitudInputDTO.getNombreUsuario());

        logger.info("Obteniendo administrador al azar desde ServicioGestorDeUsuarios...");
        Long adminId = aServiceGestorUsuarios.obtenerAdminIdAlAzar().block();

        if (adminId == null) {
            logger.warning("No se encontraron administradores disponibles - solicitud no guardada");
            return;
        }

        logger.info("Administrador asignado - ID: " + adminId);
        solicitud.setAdminId(adminId);
        solicitudEliminacionRepository.save(solicitud);
        logger.info("Solicitud de eliminación guardada exitosamente - ID: " + solicitud.getId());
    }


    @Override
    public void aceptarSolicitud(Long id) {
        logger.info("Aceptando solicitud de eliminación ID: " + id);

        // 1) Buscar la solicitud de forma segura
        SolicitudDeEliminacion solicitud = solicitudEliminacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la solicitud de eliminación con ID " + id));

        // Si ya no está pendiente, no la vuelvo a procesar
        if (solicitud.getEstado() != TipoEstado.PENDIENTE) {
            logger.warning("La solicitud ID " + id + " ya fue procesada con estado: " + solicitud.getEstado());
            return;
        }

        // 2) Buscar el hecho asociado de forma segura
        Long idHecho = solicitud.getHecho_id();
        Hecho hecho = hechoRepository.findById(idHecho)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el hecho asociado a la solicitud. Hecho ID = " + idHecho));

        // 3) Marcar el hecho como eliminado lógicamente
        hecho.setEliminado(true);
        hecho.setFechaActualizacion(LocalDateTime.now());

        // 4) Intentar eliminar el hecho en la fuente externa
        try {
            eliminarHechoEnFuente(hecho);
        } catch (Exception e) {
            logger.warning("Error eliminando hecho en fuente externa para Hecho ID " + hecho.getId()
                    + ": " + e.getMessage());
            // Si preferís que acá falle todo, podés volver a tirar la excepción.
            // throw e;
        }

        // 5) Cambiar estado de la solicitud
        solicitud.cambiarEstado(TipoEstado.ACEPTADO);

        // 6) Guardar cambios en BD local
        hechoRepository.save(hecho);
        solicitudEliminacionRepository.save(solicitud);

        logger.info("Solicitud de eliminación ID " + id + " aceptada correctamente para Hecho ID " + idHecho);
    }

    public void eliminarHechoEnFuente(Hecho hecho){
        String ruta = hecho.getFuente().getNombre();
        TipoFuente tipo = hecho.getFuente().getTipoFuente();
        switch (tipo) {
            case ESTATICA -> aServiceEstatica.eliminarHecho(hecho.getIdExterno()).block();
            case PROXY -> aServiceProxy.eliminarHecho(hecho.getIdExterno()).block();
            case DINAMICA -> aServiceDinamica.eliminarHecho(hecho.getIdExterno()).block();
            default -> throw new UnsupportedOperationException("El tipo de fuente del hecho " + hecho.getId() + " no es valido");
        }

    }


    @Override
    public void rechazarSolicitud(Long id){

        SolicitudDeEliminacion solicitudDeEliminacion = solicitudEliminacionRepository.findById(id).get();
        //solicitudDeEliminacion.cambiarEstado(TipoEstado.RECHAZADO);

        // LA CONSIGNA DICE QUE UNA VEZ RECHAZADA, SE ELIMINA POR COMPLETO.
        solicitudEliminacionRepository.deleteById(solicitudDeEliminacion.getId());
    }

    @Override
    public List<SolicitudDeEliminacion> obtenerSolicitudesPendientesPorAdmin(Long adminId) {
        logger.info("Obteniendo solicitudes pendientes para admin ID: " + adminId);
        List<SolicitudDeEliminacion> solicitudes = solicitudEliminacionRepository.findByAdminIdAndEstado(adminId, TipoEstado.PENDIENTE);
        logger.info("Se encontraron " + solicitudes.size() + " solicitudes pendientes");
        return solicitudes;
    }
}
