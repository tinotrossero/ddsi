package __tpa_mi_no_grupo_07.test.Agregador;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioCategoria;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioDePertenencia;
import __tpa_mi_no_grupo_07.models.repository.ICategoriaRepository;
import __tpa_mi_no_grupo_07.models.repository.IColeccionesRepository;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import __tpa_mi_no_grupo_07.services.IAgregadorService;
import __tpa_mi_no_grupo_07.services.impl.HechoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import __tpa_mi_no_grupo_07.models.entities.Fuentes.*;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AgregadorTest {

    @Autowired
	private HechoService hechoService;

	
    @Autowired
	private ICategoriaRepository categoriaRepository;

	@Autowired
	private IHechoRepository hechoRepository;

	@Autowired
	private IAgregadorService agregadorService;

	@Autowired
	private IColeccionesRepository coleccionesRepository;
	// private final AtomicLong idGenerator = new AtomicLong(1);



    @Test
	void testColeccionConHechosDeCualquierFuente(){
		Categoria granizoDeGranTamanio = new Categoria("Granizo de gran tamanio");
		this.categoriaRepository.guardar(granizoDeGranTamanio);

		CriterioDePertenencia criterioCategoria = new CriterioCategoria(granizoDeGranTamanio);
		Coleccion coleccion = new Coleccion("Granizo en X", "...", criterioCategoria);
		Fuente fuenteDummyP = new Fuente("Dummy",TipoFuente.PROXY,"Jijoooooo");
		Fuente fuenteDummyE = new Fuente("Dummy",TipoFuente.ESTATICA,"Jijoooooo");
		Fuente fuenteDummyD = new Fuente("Dummy",TipoFuente.DINAMICA,"Jijoooooo");

		Hecho hechoDummyIni =   new Hecho("Dummy", "...", granizoDeGranTamanio, new Ubicacion(-34.609653935084694, -58.392586274736125 ),
				TipoOrigen.CARGA_MANUAL, LocalDateTime.now(),fuenteDummyE);
		Hecho hechoDummyE = new Hecho("Dummy", "...", granizoDeGranTamanio, new Ubicacion(-34.609653935084694, -58.392586274736125 ),
				TipoOrigen.CARGA_MANUAL, LocalDateTime.now(),fuenteDummyE);
		Hecho hechoDummyP = new Hecho("Dummy", "...", granizoDeGranTamanio, new Ubicacion(-34.609653935084694, -58.392586274736125 ),
				TipoOrigen.CARGA_MANUAL, LocalDateTime.now(),fuenteDummyP);
		Hecho hechoDummyD = new Hecho("Dummy", "...", granizoDeGranTamanio, new Ubicacion(-34.609653935084694, -58.392586274736125 ),
				TipoOrigen.CARGA_MANUAL, LocalDateTime.now(),fuenteDummyD);

		hechoRepository.guardar(hechoDummyD);
		hechoRepository.guardar(hechoDummyE);
		hechoRepository.guardar(hechoDummyP);

		coleccionesRepository.guardar(coleccion);
		coleccion.agregarHecho(hechoDummyIni);


		// El repositorio de hechos tiene hechos de todas las fuentes
		assertEquals(true,hechoRepository.buscarPorTipo(TipoFuente.DINAMICA));
		assertEquals(true,hechoRepository.buscarPorTipo(TipoFuente.ESTATICA));
		assertEquals(true, hechoRepository.buscarPorTipo(TipoFuente.PROXY));

		/// Interviene el agregador con el refresco de colecciones.
		agregadorService.refrescarColecciones();

		// La coleccion tiene hechos de todas las fuentes.
		assertEquals(true,coleccionesRepository.buscarPorTipo(coleccion, TipoFuente.PROXY));
		assertEquals(true,coleccionesRepository.buscarPorTipo(coleccion, TipoFuente.ESTATICA));
		assertEquals(true,coleccionesRepository.buscarPorTipo(coleccion, TipoFuente.DINAMICA));


	}
}
