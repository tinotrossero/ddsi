package __tpa_mi_no_grupo_07.services;

import java.util.List;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.FuenteDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;

public interface IFuenteService {

    void importarHechosDeFuente(Fuente fuente);

    public Long cargarFuente(String nombre, String ruta);

    public List<HechoDTO> buscarHechos();

    public List<HechoDTO> buscarHechosDeFuente(String fuente_id);

    public void borrarHechos(List<HechoDTO> hechos);

    public void borrarHecho(String hecho_id);

    public Fuente DTOToFuente(FuenteDTO fuente);

    public List<Long> buscarFuentes();



    
}
