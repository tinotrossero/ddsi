package __tpa_mi_no_grupo_07.models.entities.Fuentes;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import java.util.List;


public interface ImportadorFuente {

    public List<Hecho> importarFuente(Fuente fuente);

}