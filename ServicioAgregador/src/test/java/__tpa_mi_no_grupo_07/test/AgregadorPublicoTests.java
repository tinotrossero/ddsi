package __tpa_mi_no_grupo_07.test;

import org.Agregador.DetectorSpam.DetectorSpam;
import org.Agregador.controllers.AgregadorControllerPublico;
import org.Agregador.helpers.HaversineUtil;
import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.input.SolicitudInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.entities.CriteriosPertenencia.CriterioDePertenencia;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.repository.*;
import org.Agregador.models.repository.impl.*;
import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IAgregadorService;
import org.Agregador.services.IColeccionService;
import org.Agregador.services.IHechoService;
import org.Agregador.services.impl.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

public class AgregadorPublicoTests {

    ICategoriaRepository categoriaRepository = new CategoriaRepository();
    ISolicitudEliminacionRepository solicitudEliminacionRepository = new SolicitudEliminacionRepository();
    FuenteRepository fuenteRepository = new FuenteRepository();
    IColeccionesRepository coleccionesRepository = new ColeccionesRepository();
    NormalizadorStrings normalizador = new NormalizadorStrings();
    IHechoRepository hechoRepository = new HechoRepository();
    IAgregadorService agregadorService = new AgregadorService(hechoRepository, coleccionesRepository, categoriaRepository, normalizador);
    IHechoService hechoService = new HechoService(hechoRepository, mock(AServiceProxy.class), mock(HaversineUtil.class),normalizador );
    IColeccionService coleccionService = new ColeccionService(hechoRepository, coleccionesRepository, categoriaRepository, normalizador, fuenteRepository, mock(ICriterioDePertenenciaRepository.class));
    IAServiceSolicitudEliminacion solicitudService = new AServiceSolicitudEliminacion(solicitudEliminacionRepository, mock(UsuarioRepository.class), mock(AdministradorRepository.class), hechoRepository, mock(DetectorSpam.class));
    AgregadorControllerPublico agregadorControllerPublico = new AgregadorControllerPublico(coleccionService, solicitudService, hechoService);


    @Test
    void crearSolicitudDeEliminacion() {
        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
        hechoRepository.guardar(hechoUno);

        SolicitudInputDTO dto = new SolicitudInputDTO(hechoUno.getId(),  "Las nubes se desplazaban lentamente sobre el valle mientras un aroma a tierra húmeda llenaba el aire. Entre los árboles, una ardilla observaba curiosa a un viajero que avanzaba por un sendero cubierto de hojas secas. El sol, tímido, aparecía entre los huecos de las ramas, dibujando sombras irregulares en el suelo. Un río cercano murmuraba historias antiguas, y el viento, suave pero constante, parecía guiar los pasos hacia un destino desconocido. Quizás, al final del camino, aguardaba una revelación inesperada."
                ,"manugomezp");
        agregadorControllerPublico.crearSolicitud(dto);
        SolicitudDeEliminacion solicitud = solicitudEliminacionRepository.buscarATodos().get(0);
        assertEquals(hechoUno.getId(),solicitud.getHecho_id());
    }

    @Test
    void obtenerHechosConNavCurada(){
        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
        Hecho hechoDos = new Hecho(Long.parseLong("222"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
        Hecho hechoTres = new Hecho(Long.parseLong("333"),"-", "--", mock(), mock(Ubicacion.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
        hechoUno.setTipoConsensos(Set.of(TipoConsenso.MAYORIA_SIMPLE));
        hechoDos.setTipoConsensos(Set.of(TipoConsenso.MAYORIA_SIMPLE));
        hechoTres.setTipoConsensos(Set.of(TipoConsenso.MAYORIA_ABSOLUTA));
        hechoRepository.guardar(List.of(hechoUno,hechoDos,hechoTres));

        Coleccion coleccion = new Coleccion("laColec", "...", mock(CriterioDePertenencia.class));
        coleccion.agregarHechoTesting(List.of(hechoUno,hechoDos,hechoTres));
        coleccion.setTipoConsenso(TipoConsenso.MAYORIA_SIMPLE);
        coleccionesRepository.guardar(coleccion);

        List<Long> ids = agregadorControllerPublico.obtenerHechosDeColeccionConNavegacion(coleccion.getId().toString(), "CURADA", null, null, null, null, null, null, null).stream().map(hecho -> Long.parseLong(hecho.getId())).toList();
        assertEquals(List.of(hechoUno.getId(), hechoDos.getId()), ids );
    }

    @Test
    void obtenerColecciones(){
        Coleccion uno = new Coleccion("Uno", "...",  mock(CriterioDePertenencia.class));
        Coleccion dos = new Coleccion("dos", "...",  mock(CriterioDePertenencia.class));
        Coleccion tres = new Coleccion("tres", "...",  mock(CriterioDePertenencia.class));

        coleccionesRepository.guardar(uno);
        coleccionesRepository.guardar(dos);
        coleccionesRepository.guardar(tres);

        List<Long> ids = agregadorControllerPublico.obtenerColecciones().stream().map(col -> Long.parseLong(col.getId())).toList();
        assertEquals(List.of(uno.getId(), dos.getId(), tres.getId()), ids);
    }

    @Test
    void obtenerHechos(){
        Fuente fuente = new Fuente(TipoFuente.ESTATICA, "Ruta");
        fuenteRepository.guardar(fuente);

        Fuente fuenteDos = new Fuente(TipoFuente.ESTATICA, "RutaDos");
        fuenteRepository.guardar(fuenteDos);

        Fuente fuenteTres = new Fuente(TipoFuente.ESTATICA, "RutaTres");
        fuenteRepository.guardar(fuenteTres);

        Ubicacion obelisco = new Ubicacion(-34.6037, -58.3816 );
        Ubicacion teatroColon = new Ubicacion(-34.6031, -58.3834);
        Ubicacion centroLaPlata = new Ubicacion(-34.9214, -57.9545);

        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(),obelisco, mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  fuente);
        Hecho hechoDos = new Hecho(Long.parseLong("222"),"-", "--", mock(),teatroColon, mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  fuenteDos);
        Hecho hechoTres = new Hecho(Long.parseLong("333"),"-", "--", mock(), centroLaPlata, mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  fuenteTres);

        hechoRepository.guardar(List.of(hechoUno,hechoDos,hechoTres));

//        AServiceProxy serviceProxy = mock(AServiceProxy.class);
//        QueryParamsHechoInputDTO query = new QueryParamsHechoInputDTO(null, null, null, null, null,"-34.60635" ,"-58.38305");
//        when(serviceProxy.obtenerHechosProxy(query)).thenReturn(null);

       List<Long> ids = agregadorControllerPublico.obtenerHechosConParam(null, null, null, null, null,"-34.60635" ,"-58.38305").stream().map(hecho -> Long.parseLong(hecho.getId())).toList();
       assertEquals(List.of(hechoUno.getId(), hechoDos.getId()),ids);

    }



}

