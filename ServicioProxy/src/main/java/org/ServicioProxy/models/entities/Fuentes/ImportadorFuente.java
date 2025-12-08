package org.ServicioProxy.models.entities.Fuentes;

import org.ServicioProxy.models.entities.Coleccion.Hecho;
import java.util.List;

import org.springframework.web.reactive.function.client.WebClient;


public interface ImportadorFuente {

    public List<Hecho> importarFuente(Fuente fuente, WebClient webClient);
    // public List<Hecho> importarHechosProxy();
    // public List<Hecho> importarColeccionProxy();
}