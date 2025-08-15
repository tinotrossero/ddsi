package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.DetectorSpam.DetectorSpam;
import __tpa_mi_no_grupo_07.models.dtos.input.SolicitudEliminacionIntputDTO;
import __tpa_mi_no_grupo_07.models.dtos.output.HechoOutputDTO;
import __tpa_mi_no_grupo_07.models.dtos.output.SolicitudEliminacionOutputDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Coleccion;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import __tpa_mi_no_grupo_07.models.repository.IColeccionesRepository;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import __tpa_mi_no_grupo_07.models.repository.ISolicitudEliminacionRepository;
import __tpa_mi_no_grupo_07.models.repository.IUsuarioRepository;
import __tpa_mi_no_grupo_07.services.IAgregadorService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class AgregadorService implements IAgregadorService {

  @Autowired
  private IHechoRepository hechoRepository;
  @Autowired
  private IUsuarioRepository usuarioRepository;
  @Autowired
  private ISolicitudEliminacionRepository solicitudEliminacionRepository;
  @Autowired
  private IColeccionesRepository coleccionesRepository;

  @Autowired
  private DetectorSpam detectorSpam;

  @Override
  public List<HechoOutputDTO> buscarHechos() {
    var hechos = this.hechoRepository.buscarATodos();
    return hechos.stream().map(this::hechoToDTO).toList();
  }

  @Override
  public HechoOutputDTO buscarHechoPorID(Long hecho_id) {
    var hecho = this.hechoRepository.buscarID(hecho_id);
    return hechoToDTO(hecho);
  }

  private HechoOutputDTO hechoToDTO(Hecho hecho) {
    var hechoDTO = new HechoOutputDTO();
    hechoDTO.setId(hecho.getId());
    hechoDTO.setCategoria(hecho.getCategoria().getTipo());
    hechoDTO.setFechaDelHecho(hecho.getFechaDelHecho().toString());
    hechoDTO.setDescripcion(hecho.getDescripcion());
    hechoDTO.setLatitud(hecho.getUbicacion().getLatitud());
    hechoDTO.setLongitud(hecho.getUbicacion().getLongitud());
    hechoDTO.setTitulo(hecho.getTitulo());
    hechoDTO.setFechaDeCarga(hecho.getFechaDeCarga().toString());
    hechoDTO.setFechaDeActualizacion(hecho.getFechaActualizacion().toString());
    return hechoDTO;
  }


  public void refrescarColecciones(){
      // Traemos los hechos no procesados, y las colecciones
      List<Hecho> hechos_no_procesados = this.hechoRepository.buscarNoProcesados();
      List<Coleccion> colecciones = this.coleccionesRepository.buscarATodos();
      //Agregamos los hechos que correspondan a cada coleccion y las guardamos(actualizamos)
      colecciones.forEach(coleccion -> {coleccion.agregarHechos(hechos_no_procesados);});
      colecciones.forEach(coleccion -> coleccionesRepository.actualizarColeccion(coleccion));
      // Seteamos los hechos como procesados, y los actualizamos
      hechos_no_procesados.forEach(hecho -> hecho.setProcesado(true));
      hechos_no_procesados.forEach(hecho -> hechoRepository.actualizar(hecho));
  }




  @Override
  public Boolean solicitarEliminarHecho(SolicitudEliminacionIntputDTO solicitudDTO) {

    if(detectorSpam.esSpam(solicitudDTO.getDescripcion())) {
      // no hago nada
    } else {
      SolicitudDeEliminacion solicitud = dtoToSolicitudEliminacion(solicitudDTO);
      solicitudEliminacionRepository.guardar(solicitud);
      Hecho hecho = hechoRepository.buscarID(solicitudDTO.getHecho_id());
        if (hecho != null) {
          hecho.setEliminado(true);
          hechoRepository.actualizar(hecho);
        } else {
          System.out.println("Hecho no encontrado para eliminación. ID: " + solicitud.getHecho_id());
        }
    }
    return true;
  }

  private SolicitudDeEliminacion dtoToSolicitudEliminacion(SolicitudEliminacionIntputDTO solicitud) {
    Long hecho_id = solicitud.getHecho_id();
    String descripcion = solicitud.getDescripcion();
    String nombreUsuario;
    if (solicitud.getId_solicitante() == null) {
      nombreUsuario = "incognito";
    }else {
      nombreUsuario = usuarioRepository.buscarID(solicitud.getId_solicitante()).getNombreUsuario();
    }
    SolicitudDeEliminacion Solicitud;
    return Solicitud = new SolicitudDeEliminacion(hecho_id, descripcion, nombreUsuario);
  }

  @Override
  public List<SolicitudEliminacionOutputDTO> VerSolicitudEliminarHechos() {
    var solicitudes = this.solicitudEliminacionRepository.buscarATodos();
    return solicitudes.stream().map(this::solicitudToDTO).toList();
  }

  private SolicitudEliminacionOutputDTO solicitudToDTO(SolicitudDeEliminacion solicitud) {
    var solicitudDTO = new SolicitudEliminacionOutputDTO();
    solicitudDTO.setDescripcion(solicitud.getDescripcion());
    solicitudDTO.setEstado(solicitud.getEstado().toString());
    solicitudDTO.setSolicitante(solicitud.getSolicitante());
    solicitudDTO.setHecho_titulo(hechoRepository.buscarID(solicitud.getHecho_id()).getTitulo());
    solicitudDTO.setHecho_id(solicitud.getHecho_id());
    return solicitudDTO;
  }

  @Override
  public Boolean verificarSolicitudEliminarHecho(SolicitudEliminacionIntputDTO solicitudDTO) {
    // TODO verificar que el que acceda a esto sea un administrador
      SolicitudDeEliminacion solicitud = dtoToSolicitudEliminacion(solicitudDTO);
      Long id_hecho = solicitud.getHecho_id();
      hechoRepository.borrar_por_ID(id_hecho);
      return true;
    }
  }

