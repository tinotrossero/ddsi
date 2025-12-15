package org.ServicioEstadisticas.schedulers;

import org.ServicioEstadisticas.services.IHechoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ObtenerEstadisticasScheduler {
    private final IHechoService hechoService;
    public ObtenerEstadisticasScheduler(IHechoService hechoService) {this.hechoService = hechoService;}

    @Scheduled(cron = "0 0 3 * * *") // A las 3 AM
    public void ObtenerEstadisticas() {
        hechoService.procesar_hechos();
    }
}
