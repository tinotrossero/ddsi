package __tpa_mi_no_grupo_07.services;

import java.util.List;

import org.springframework.web.reactive.function.client.WebClient;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.FuenteDTO;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;

public interface IFuenteService {

    public void importarHechosDeFuente(Fuente fuente);
    public Long cargarFuente(String nombre, String ruta);
    public void borrarHechos(List<HechoDTO> hechos);
    public List<HechoDTO> buscarHechos();
    public List<HechoDTO> buscarHechosDeFuente(String fuente_id);
    public void borrarHecho(String hecho_id);
}
