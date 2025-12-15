package __tpa_mi_no_grupo_07.test;

import org.Agregador.controllers.AgregadorControllerAdministrativo;

import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.ColeccionInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.entities.CriteriosPertenencia.CriterioFecha;
import org.Agregador.models.entities.CriteriosPertenencia.CriterioPertenencia;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.repository.*;

import org.Agregador.services.IAServiceSolicitudEliminacion;
import org.Agregador.services.IColeccionService;
import org.Agregador.services.IFuenteService;
import org.Agregador.services.impl.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;


//@SpringBootTest(classes = Application.class)
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class AgregadorAdministrativoTests {
//
//	ICategoriaRepository categoriaRepository;
//	ISolicitudEliminacionRepository solicitudEliminacionRepository;
//	IFuenteRepository fuenteRepository;
//	IColeccionesRepository coleccionesRepository;
//	NormalizadorStrings normalizador;
//	IHechoRepository hechoRepository;
//	IColeccionService coleccionService;
//	IAServiceSolicitudEliminacion solicitudService;
//	AgregadorControllerAdministrativo agregadorAdministrativoController;
//
//	@BeforeEach
//	void setup() {
//		// Mockeo repositorios JPA
//		categoriaRepository = mock(ICategoriaRepository.class);
//		solicitudEliminacionRepository = mock(ISolicitudEliminacionRepository.class);
//		fuenteRepository = mock(IFuenteRepository.class);
//		coleccionesRepository = mock(IColeccionesRepository.class);
//		hechoRepository = mock(IHechoRepository.class);
//
//		normalizador = new NormalizadorStrings();
//		coleccionService = new ColeccionService(hechoRepository, coleccionesRepository, categoriaRepository, normalizador, fuenteRepository);
//		solicitudService = new AServiceSolicitudEliminacion(solicitudEliminacionRepository, mock(IUsuarioRepository.class), mock(IAdministradorRepository.class), hechoRepository, mock(org.Agregador.DetectorSpam.DetectorSpam.class), mock(), mock(), mock());
//		agregadorAdministrativoController = new AgregadorControllerAdministrativo(coleccionService, solicitudService, mock(IFuenteService.class), mock(), mock());
//	}
//
//
////	@Test
//////	void contextLoads() {
//////		assertNotNull(categoriaRepository);
//////		assertNotNull(hechoRepository);
//////		assertNotNull(coleccionesRepository);
//////		assertNotNull(fuenteRepository);
//////	}
//
//
//	@Test
//	void agregarYModificarAlgoritmoDeConsenso(){
//		Coleccion coleccion = new Coleccion("--", "..",mock(CriterioPertenencia.class), TipoConsenso.MAYORIA_ABSOLUTA);
//        coleccionesRepository.save(coleccion);
//        String id = coleccion.getId().toString();
//        agregadorAdministrativoController.modificarConsensoDeColeccion(id,"MULTIPLES_MENCIONES");
//
//		assertEquals(TipoConsenso.MULTIPLES_MENCIONES, coleccion.getTipoConsenso());
//	}
//
//
//	@Test
//	void crearUnaColeccion() {
//      LocalDateTime fecha = LocalDateTime.of(2025, 7, 17, 0, 0);
//      LocalDateTime otraFecha = LocalDateTime.of(2025, 9, 10, 23, 59, 59);
//      LocalDateTime yOtra = LocalDateTime.of(2025, 8, 9, 23, 59, 59);
//
//      Fuente fuente = new Fuente(TipoFuente.ESTATICA, "UnaRuta");
//      Fuente fuenteDos = new Fuente(TipoFuente.ESTATICA, "OtraRuta");
//      fuenteRepository.save(fuente);
//      fuenteRepository.save(fuenteDos);
//      Long fuenteId = fuente.getIdInterno();
//     // Long fuenteDosId = fuenteDos.getIdInterno();
//
//      Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(Categoria.class), mock(Ubicacion.class),mock(TipoOrigen.class), fecha, mock(LocalDateTime.class),  mock(LocalDateTime.class),  fuente);
//      Hecho hechoDos = new Hecho(Long.parseLong("222"),"-", "--",  mock(Categoria.class), mock(Ubicacion.class),mock(TipoOrigen.class), otraFecha, mock(LocalDateTime.class),  mock(LocalDateTime.class), fuente);
//      Hecho hechoTres = new Hecho(Long.parseLong("333"),"-", "--",  mock(Categoria.class), mock(Ubicacion.class),mock(TipoOrigen.class), yOtra, mock(LocalDateTime.class),  mock(LocalDateTime.class),  fuente);
//      Hecho hechoCuatro = new Hecho(Long.parseLong("444"),"-", "--",  mock(Categoria.class), mock(Ubicacion.class),mock(TipoOrigen.class), yOtra, mock(LocalDateTime.class),  mock(LocalDateTime.class),  fuenteDos);
//
//
//        hechoRepository.saveAll(List.of(hechoUno,hechoDos,hechoTres, hechoCuatro));
//
//      List<String> criterios = List.of("Fecha");
//      List<Long> fId = List.of(fuenteId);
//
//      ColeccionInputDTO coleccionInputDTO = new ColeccionInputDTO("Titulo", "descrp", List.of(),criterios,null, null, null, null, "2025-07-10 00:00:00", "2025-08-10 23:59:59", fId);
//      agregadorAdministrativoController.crearColeccion(coleccionInputDTO);
//      assertNotNull(coleccionesRepository.findAll());
//      Long id = coleccionesRepository.findAll().get(0).getId();
//      assertEquals(List.of(hechoUno, hechoTres), coleccionesRepository.findById(id).get().getHechos());
//	}
//
//	@Test
//	void obtenerHechosDeColeccion(){
//		Categoria cat1 = new Categoria("cat1");
//		Categoria cat2 = new Categoria("cat2");
//        categoriaRepository.save(cat1);
//        categoriaRepository.save(cat2);
//
//        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", cat1, mock(Ubicacion.class),mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
//        Hecho hechoDos = new Hecho(Long.parseLong("222"),"-", "--", cat2, mock(Ubicacion.class),mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
//        Hecho hechoTres = new Hecho(Long.parseLong("333"),"-", "--", cat1, mock(Ubicacion.class),mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
//
//        hechoRepository.saveAll(List.of(hechoUno,hechoDos,hechoTres));
//
//        Coleccion coleccion = new Coleccion("Titulo", "descrp", mock(CriterioPertenencia.class));
//        coleccion.agregarHechoTesting(List.of(hechoUno, hechoDos, hechoTres));
//        coleccionesRepository.save(coleccion);
//
//		List<HechoOutputDTO> hechos = agregadorAdministrativoController.obtenerHechosDeColeccion(coleccion.getId().toString(), "cat1", null, null, null, null, null, null);
//		List<Long> dtoIds = hechos.stream().map(HechoOutputDTO::getIdInterno).toList();
//		List<Long> hechoIds = List.of(hechoUno.getId(), hechoTres.getId());
//
//		assertEquals(hechoIds, dtoIds);
//	}
//
//	@Test
//	void altaBajaFuentesDeUnaColeccion(){
//		Fuente fuente = new Fuente(TipoFuente.ESTATICA, "unaRuta");
//		fuenteRepository.save(fuente);
//
//		Fuente fuenteDos = new Fuente(TipoFuente.ESTATICA, "OtraRuta");
//		fuenteRepository.save(fuenteDos);
//
//		Coleccion coleccion = new Coleccion("Titulo","Descripcion", mock(CriterioPertenencia.class));
//		coleccion.agregarFuente(fuenteDos);
//
//		coleccionesRepository.save(coleccion);
//
//		assertEquals(coleccion.getFuentes(), List.of(fuenteDos));
//
//		agregadorAdministrativoController.agregarFuente(coleccion.getId().toString(),"unaRuta");
//		agregadorAdministrativoController.eliminarFuente(coleccion.getId().toString(),"OtraRuta");
//
//		assertEquals(coleccion.getFuentes(), List.of(fuente));
//	}
//
//
//
//	@Test
//	void aceptarRechazarSolicitudes(){
//        String descripcion = "Las nubes se desplazaban lentamente sobre el valle mientras un aroma a tierra húmeda llenaba el aire. Entre los árboles, una ardilla observaba curiosa a un viajero que avanzaba por un sendero cubierto de hojas secas. El sol, tímido, aparecía entre los huecos de las ramas, dibujando sombras irregulares en el suelo. Un río cercano murmuraba historias antiguas, y el viento, suave pero constante, parecía guiar los pasos hacia un destino desconocido. Quizás, al final del camino, aguardaba una revelación inesperada.";
//
//        Hecho hechoUno = new Hecho(Long.parseLong("111"),"-", "--", mock(), mock(Ubicacion.class),mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
//        Hecho hechoDos = new Hecho(Long.parseLong("222"),"-", "--", mock(), mock(Ubicacion.class),mock(TipoOrigen.class), mock(LocalDateTime.class), mock(LocalDateTime.class),  mock(LocalDateTime.class),  mock(Fuente.class));
//
//        hechoRepository.save(hechoUno);
//        hechoRepository.save(hechoDos);
//
//		SolicitudDeEliminacion soliElimA = new SolicitudDeEliminacion(Long.parseLong("1"), descripcion, "mgomezp");
//		SolicitudDeEliminacion soliElimR = new SolicitudDeEliminacion(Long.parseLong("2"), descripcion, "mgomezp");
//
//        soliElimA.setHecho_id(hechoUno.getId());
//        soliElimR.setHecho_id(hechoDos.getId());
//
//		solicitudEliminacionRepository.save(soliElimR);
//		solicitudEliminacionRepository.save(soliElimA);
//
//		agregadorAdministrativoController.aceptarSolicitud(soliElimA.getId().toString());
//		assertNull(hechoRepository.findById(soliElimA.getHecho_id()).get());
//
//		agregadorAdministrativoController.rechazarSolicitud(soliElimR.getId().toString());
//        assertNotNull(hechoRepository.findById(soliElimR.getHecho_id()).get());
//	}
//
//	@Test
//	void eliminarColeccion(){
//		Coleccion coleccion = mock(Coleccion.class);
//		coleccion.setId(Long.parseLong("77"));
//
//		coleccionesRepository.save(coleccion);
//
//		agregadorAdministrativoController.eliminarColeccion("77");
//
//		assertNull(coleccionesRepository.findById(Long.parseLong("77")).get());
//	}
//
//	@Test
//	void actualizarColeccion(){
//		Coleccion coleccion = new Coleccion("UnTitulo", "unaDescripcion", mock(CriterioFecha.class));
//
//		coleccionesRepository.save(coleccion);
//
//		ColeccionInputDTO dto = new ColeccionInputDTO(coleccion.getId(), "OtroTitulo", null);
//
//		assertEquals("UnTitulo", coleccionesRepository.findById(coleccion.getId()).get().getTitulo());
//		assertEquals("unaDescripcion", coleccionesRepository.findById(coleccion.getId()).get().getDescripcion());
//		agregadorAdministrativoController.actualizarColeccion(dto,coleccion.getId().toString());
//		assertEquals("OtroTitulo", coleccionesRepository.findById(coleccion.getId()).get().getTitulo());
//		assertEquals("unaDescripcion", coleccionesRepository.findById(coleccion.getId()).get().getDescripcion());
//
//	}





}
