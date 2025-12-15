package org.ServicioEstadisticas.seeders;

import org.ServicioEstadisticas.services.IHechoService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SeederService implements ApplicationRunner {

    private final IHechoService hechoService;

    public SeederService(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println(">>> Iniciando SeederService: Obteniendo hechos al arrancar la aplicación...");
        hechoService.procesar_hechos();
        System.out.println(">>> SeederService: Hechos procesados correctamente.");
    }
}
