package org.Agregador.schedulers;



import org.Agregador.services.IAgregadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;


@Component
public class RefrescoColeccionesScheduler {
    private final IAgregadorService agregadorService;
    private static final Logger logger = Logger.getLogger(RefrescoColeccionesScheduler.class.getName());

    public RefrescoColeccionesScheduler(IAgregadorService agregadorService) {this.agregadorService = agregadorService;}

    @Scheduled(initialDelay = 1000*30, fixedRate = 1000*60*1) //1000 ms = 1 s  CADA 1 MIN
    public void refrescarColecciones() {
        logger.info(">>> Iniciando scheduler de refresco de colecciones");

        agregadorService.refrescarColecciones().subscribe(
            unused -> logger.info(">>> Refresco de colecciones completado exitosamente"),
            error -> logger.severe(">>> Error en refresco de colecciones: " + error.getMessage())
        );
    }
}
