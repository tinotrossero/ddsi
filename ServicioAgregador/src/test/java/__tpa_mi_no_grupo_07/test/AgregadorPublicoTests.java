package __tpa_mi_no_grupo_07.test;

import org.Agregador.controllers.AgregadorControllerPublico;
import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.entities.CriteriosPertenencia.CriterioPertenencia;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.repository.*;

import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IColeccionService;
import org.Agregador.services.IHechoService;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

@SpringBootTest
public class AgregadorPublicoTests {

//    @Autowired
//    ICategoriaRepository categoriaRepository;
//    @Autowired
//    ISolicitudEliminacionRepository solicitudEliminacionRepository;
//    @Autowired
//    IFuenteRepository fuenteRepository;
//    @Autowired
//    IColeccionesRepository coleccionesRepository;
//    @Autowired
//    IHechoRepository hechoRepository;
//    @Autowired
//    NormalizadorStrings normalizador;
//    @Autowired
//    IHechoService hechoService;
//    @Autowired
//    IColeccionService coleccionService;
//    @Autowired
//    IAServiceSolicitudEliminacion solicitudService;
//    @Autowired
//    AgregadorControllerPublico agregadorControllerPublico;
//
//
//    @Test
//    void crearSolicitudDeEliminacion() {
//        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), mock());
//        hechoRepository.save(hechoUno);
//
//        SolicitudInputDTO dto = new SolicitudInputDTO(hechoUno.getId(),  "Las nubes se desplazaban lentamente sobre el valle mientras un aroma a tierra húmeda llenaba el aire. Entre los árboles, una ardilla observaba curiosa a un viajero que avanzaba por un sendero cubierto de hojas secas. El sol, tímido, aparecía entre los huecos de las ramas, dibujando sombras irregulares en el suelo. Un río cercano murmuraba historias antiguas, y el viento, suave pero constante, parecía guiar los pasos hacia un destino desconocido. Quizás, al final del camino, aguardaba una revelación inesperada."
//                ,"manugomezp");
//        agregadorControllerPublico.crearSolicitud(dto);
//        SolicitudDeEliminacion solicitud = solicitudEliminacionRepository.findAll().get(0);
//        assertEquals(hechoUno.getId(),solicitud.getHecho_id());
//    }
//
////    @Test
////    void obtenerHechosConNavCurada(){
////        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), mock());
////        Hecho hechoDos = new Hecho(Long.parseLong("222"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), mock());
////        Hecho hechoTres = new Hecho(Long.parseLong("333"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), mock());
////        hechoUno.setTipoConsensos(Set.of(TipoConsenso.MAYORIA_SIMPLE));
////        hechoDos.setTipoConsensos(Set.of(TipoConsenso.MAYORIA_SIMPLE));
////        hechoTres.setTipoConsensos(Set.of(TipoConsenso.MAYORIA_ABSOLUTA));
////        hechoRepository.saveAll(List.of(hechoUno,hechoDos,hechoTres));
////
////        Coleccion coleccion = new Coleccion("laColec", "...", mock(CriterioPertenencia.class));
////        coleccion.agregarHechoTesting(List.of(hechoUno,hechoDos,hechoTres));
////        coleccion.setTipoConsenso(TipoConsenso.MAYORIA_SIMPLE);
////        coleccionesRepository.save(coleccion);
////
////        List<Long> ids = agregadorControllerPublico.obtenerHechosDeColeccionConNavegacion(coleccion.getId().toString(), "CURADA", null, null, null, null, null, null, null).stream().map(HechoOutputDTO::getIdInterno).toList();
////        assertEquals(List.of(hechoUno.getId(), hechoDos.getId()), ids );
////    }
//
//    @Test
//    void obtenerColecciones(){
//        Coleccion uno = new Coleccion("Uno", "...",  mock(CriterioPertenencia.class));
//        Coleccion dos = new Coleccion("dos", "...",  mock(CriterioPertenencia.class));
//        Coleccion tres = new Coleccion("tres", "...",  mock(CriterioPertenencia.class));
//
//        coleccionesRepository.save(uno);
//        coleccionesRepository.save(dos);
//        coleccionesRepository.save(tres);
//
//        List<Long> ids = agregadorControllerPublico.obtenerColecciones().stream().map(col -> Long.parseLong(String.valueOf(col.getId()))).toList();
//        assertEquals(List.of(uno.getId(), dos.getId(), tres.getId()), ids);
//    }
//
//  /*  @Test
//    void obtenerHechos(){
//        Fuente fuente = new Fuente(TipoFuente.ESTATICA, "Ruta");
//        fuenteRepository.guardar(fuente);
//
//        Fuente fuenteDos = new Fuente(TipoFuente.ESTATICA, "RutaDos");
//        fuenteRepository.guardar(fuenteDos);
//
//        Fuente fuenteTres = new Fuente(TipoFuente.ESTATICA, "RutaTres");
//        fuenteRepository.guardar(fuenteTres);
//
//        Ubicacion obelisco = new Ubicacion(-34.6037, -58.3816 );
//        Ubicacion teatroColon = new Ubicacion(-34.6031, -58.3834);
//        Ubicacion centroLaPlata = new Ubicacion(-34.9214, -57.9545);
//
//        Hecho hechoUno = new Hecho(Long.parseLong("111"),"Titulo UNO", "desc", mock(Categoria.class), obelisco, mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), fuente);
//        Hecho hechoDos = new Hecho(Long.parseLong("111"),"Titulo DOS", "desc", mock(Categoria.class), teatroColon, mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), fuenteDos);
//        Hecho hechoTres = new Hecho(Long.parseLong("111"),"Titulo TRES", "desc", mock(Categoria.class), centroLaPlata, mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class), fuenteTres);
//
//        hechoRepository.guardar(List.of(hechoUno,hechoDos,hechoTres));
//
//
//       List<Long> ids = agregadorControllerPublico.obtenerHechosConParam(null, null, null, null, null,"-34.60635" ,"-58.38305").stream().map(HechoOutputDTO::getIdInterno).toList();
//       assertEquals(List.of(hechoUno.getId(), hechoDos.getId()),ids);
//
//    }
//   */




}

