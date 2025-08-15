package __tpa_mi_no_grupo_07.schedulers;


import __tpa_mi_no_grupo_07.services.IAgregadorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;



@Component
public class RefrescoColeccionesScheduler {
    private final IAgregadorService agregadorService;
    public RefrescoColeccionesScheduler(IAgregadorService agregadorService) {this.agregadorService = agregadorService;}

    @Scheduled(fixedRate = 1000) //1000 ms = 1 s
    public void refrescarColecciones() {
        agregadorService.refrescarColecciones();
        Logger.getAnonymousLogger().info("77");
    }//TODO REVISAR/RE HACER ESTE CRON
}
