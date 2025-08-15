package __tpa_mi_no_grupo_07.services;

import __tpa_mi_no_grupo_07.models.dtos.input.SolicitudEliminacionIntputDTO;
import __tpa_mi_no_grupo_07.models.dtos.output.HechoOutputDTO;
import __tpa_mi_no_grupo_07.models.dtos.output.SolicitudEliminacionOutputDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public interface IAgregadorService {

  public List<HechoOutputDTO> buscarHechos();

  public HechoOutputDTO buscarHechoPorID(Long hecho_id);

  public Boolean solicitarEliminarHecho(SolicitudEliminacionIntputDTO solicitudDTO);

  public List<SolicitudEliminacionOutputDTO> VerSolicitudEliminarHechos();

  public Boolean verificarSolicitudEliminarHecho(SolicitudEliminacionIntputDTO solicitudDTO);

  public void refrescarColecciones();

}
