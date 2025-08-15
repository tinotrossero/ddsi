package __tpa_mi_no_grupo_07.models.entities.Fuentes;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import java.util.List;

import org.springframework.web.reactive.function.client.WebClient;


public interface ImportadorFuente {

    public List<Hecho> importarFuente(Fuente fuente, WebClient webClient);
    // public List<Hecho> importarHechosProxy();
    // public List<Hecho> importarColeccionProxy();
}