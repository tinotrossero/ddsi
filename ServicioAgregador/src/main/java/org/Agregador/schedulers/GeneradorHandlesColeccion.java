package org.Agregador.schedulers;

import org.Agregador.models.entities.Coleccion.Coleccion;
import org.Agregador.models.repository.IColeccionesRepository;
import org.Agregador.services.IAgregadorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Logger;

@Component
public class GeneradorHandlesColeccion {
    private final IColeccionesRepository coleccionRepository;

    public GeneradorHandlesColeccion(IColeccionesRepository coleccionRepository) {
        this.coleccionRepository = coleccionRepository;
    }

    @Scheduled( fixedRate = 1000*60*15) //1000 ms = 1 s CADA 15 MIN
    public void generarHandlesColecciones() {
        List<Coleccion>  colecciones = coleccionRepository.findAll();
        for(Coleccion coleccion : colecciones) {
                coleccion.generarHandle(coleccion.getId());
                coleccionRepository.save(coleccion);
        }
        Logger.getAnonymousLogger().info("Generando Handles");
    }
}
