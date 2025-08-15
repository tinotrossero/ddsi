package org.Agregador.services.impl;

import org.Agregador.DetectorSpam.IDetectorDeSpam;
import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.entities.SolicitudDeEliminacion.TipoEstado;
import org.Agregador.models.entities.Usuario.Administrador;
import org.Agregador.models.repository.IAdministradorRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.models.repository.ISolicitudEliminacionRepository;
import org.Agregador.models.repository.IUsuarioRepository;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.logging.Logger;

@Service
public class AServiceSolicitudEliminacion implements IAServiceSolicitudEliminacion {

    @Autowired
    public ISolicitudEliminacionRepository solicitudEliminacionRepository;
    @Autowired
    public IUsuarioRepository usuarioRepository;
    @Autowired
    public IAdministradorRepository administradorRepository;
    @Autowired
    public IHechoRepository hechoRepository;
    @Autowired
    private IDetectorDeSpam detectorDeSpam;

    public AServiceSolicitudEliminacion(ISolicitudEliminacionRepository solicitudEliminacionRepository, IUsuarioRepository usuarioRepository,
                                        IAdministradorRepository administradorRepository, IHechoRepository hechoRepository, IDetectorDeSpam detectorDeSpam){
        this.hechoRepository = hechoRepository;
        this.usuarioRepository = usuarioRepository;
        this.detectorDeSpam = detectorDeSpam;
        this.solicitudEliminacionRepository = solicitudEliminacionRepository;
        this.administradorRepository = administradorRepository;
    }


    private static final Logger logger = Logger.getLogger(AServiceSolicitudEliminacion.class.getName());

    @Override
    public void recibirSolicitud(SolicitudInputDTO solicitudInputDTO){
        //VERIFICO SPAM. SI ES SPAM SE RECHAZA LA SOLICITUD (NO SE GUARDA)
        if (detectorDeSpam.esSpam(solicitudInputDTO.getDescripcion())) {
            logger.warning("Solicitud detectada como SPAM: '" + solicitudInputDTO.getDescripcion() + "'");
            return;
        }
        SolicitudDeEliminacion solicitud = new SolicitudDeEliminacion(solicitudInputDTO.getIdHecho(),
                solicitudInputDTO.getDescripcion(),solicitudInputDTO.getNombreUsuario());

        Administrador administrador = administradorRepository.buscarAlAzar();
        solicitud.setAdminEncargado(administrador);
        solicitudEliminacionRepository.guardar(solicitud);
    }


    @Override
    public void aceptarSolicitud(Long id){
        //TODO ENVIAR MENSAJE A USUARIO QUE EFECTUO LA SOLICITUD???
        SolicitudDeEliminacion solicitudDeEliminacion = solicitudEliminacionRepository.buscarID(id);
        Hecho hecho = hechoRepository.buscarID(solicitudDeEliminacion.getHecho_id());
        hecho.setEliminado(true);
        hecho.setFechaActualizacion(LocalDateTime.now());
        solicitudDeEliminacion.cambiarEstado(TipoEstado.ACEPTADO);
        //TODO REVISAR ORIGEN DEL HECHO Y ACTUALIZARLO
        /*
        EJEMPLO DE COMO SERIA
        Fuente fuente = hecho.getFuente();
        ENVIAR POST A ESTA FUENTE CON EL ID HEHCO Y QUE FUE ELIMINADO
         */
        hechoRepository.actualizar(hecho);
        solicitudEliminacionRepository.actualizar(solicitudDeEliminacion);
    }
    @Override
    public void rechazarSolicitud(Long id){
        //TODO ENVIAR MENSAJE A USUARIO QUE EFECTUO LA SOLICITUD???
        SolicitudDeEliminacion solicitudDeEliminacion = solicitudEliminacionRepository.buscarID(id);
        //solicitudDeEliminacion.cambiarEstado(TipoEstado.RECHAZADO);

        // LA CONSIGNA DICE QUE UNA VEZ RECHAZADA, SE ELIMINA POR COMPLETO.
        solicitudEliminacionRepository.eliminarPorId(solicitudDeEliminacion.getId());
    }
}
