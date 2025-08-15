package org.Agregador.schedulers;



import org.Agregador.services.IAgregadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;


@Component
public class RefrescoColeccionesScheduler {
    private final IAgregadorService agregadorService;
    public RefrescoColeccionesScheduler(IAgregadorService agregadorService) {this.agregadorService = agregadorService;}

    @Scheduled(fixedRate = 1000*60*60) //1000 ms = 1 s
    public void refrescarColecciones() {
        agregadorService.refrescarColecciones().subscribe();
                //.doOnSuccess() --> Un logger para estos casos.
                //.doOnError()

        Logger.getAnonymousLogger().info("77");
    }//TODO REVISAR/RE HACER ESTE CRON
}
