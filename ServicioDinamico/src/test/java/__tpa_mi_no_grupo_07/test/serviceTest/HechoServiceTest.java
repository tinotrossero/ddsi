package __tpa_mi_no_grupo_07.test.serviceTest;

import org.ServicioDinamico.models.dtos.input.ContenidoMultimediaDTO;
import org.ServicioDinamico.models.dtos.input.CreacionHechoInputDTO;
import org.ServicioDinamico.models.dtos.input.EdicionHechoInputDTO;
import org.ServicioDinamico.models.dtos.output.HechoOutputDTO;
import org.ServicioDinamico.models.entities.Hechos.*;
import org.ServicioDinamico.models.repository.IHechoHistorialRepository;
import org.ServicioDinamico.models.repository.IHechoRepository;
import org.ServicioDinamico.services.impl.HechoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class HechoServiceTest {

    @Mock
    private IHechoRepository hechosRepository;

    @Mock
    private IHechoHistorialRepository hechoHistorialRepository;

    @InjectMocks
    private HechoService hechoService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCrearHecho() {
        // Arrange
        CreacionHechoInputDTO inputDTO = new CreacionHechoInputDTO();
        inputDTO.setTitulo("Título de prueba");
        inputDTO.setDescripcion("Descripción de prueba");
        inputDTO.setCategoria("Seguridad");
        inputDTO.setLatitud(-34.6037);
        inputDTO.setLongitud(-58.3816);
        inputDTO.setFechaDelHecho(java.time.LocalDate.now());
        inputDTO.setContenidosMultimedia(new ArrayList<>());

        when(hechosRepository.save(any(Hecho.class))).thenReturn(new Hecho());

        // Act
        hechoService.crearHecho(inputDTO, 1L);

        // Assert
        verify(hechosRepository, times(1)).save(any(Hecho.class));
    }

    @Test
    public void testEditarHechoDentroDeLaVentana() {
        // Arrange
        EdicionHechoInputDTO inputDTO = new EdicionHechoInputDTO();
        inputDTO.setId(1L);
        inputDTO.setTitulo("Título editado");
        inputDTO.setDescripcion("Descripción editada");
        inputDTO.setCategoria("Categoria Nueva");
        inputDTO.setLatitud(-34.6037);
        inputDTO.setLongitud(-58.3816);
        inputDTO.setContenidosMultimedia(new ArrayList<>());

        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);

        Hecho hechoExistente = new Hecho("Título original", "Descripción original",
                "Categoria Original", new ArrayList<>(), ubicacion,
                TipoOrigen.CARGA_CONTRIBUYENTE, LocalDateTime.now().minusDays(3), 1L);
        hechoExistente.setId(1L);

        when(hechosRepository.findById(1L)).thenReturn(Optional.of(hechoExistente));
        when(hechosRepository.save(any(Hecho.class))).thenReturn(hechoExistente);
        when(hechoHistorialRepository.save(any(HechoHistorial.class))).thenReturn(new HechoHistorial());

        // Act
        hechoService.editarHecho(inputDTO, 1L, "USER");

        // Assert
        verify(hechoHistorialRepository, times(1)).save(any(HechoHistorial.class));
        verify(hechosRepository, times(1)).save(any(Hecho.class));
        assertEquals("Título editado", hechoExistente.getTitulo());
        assertEquals("Descripción editada", hechoExistente.getDescripcion());
    }

    @Test
    public void testEditarHechoFueraDeLaVentana() {
        // Arrange
        EdicionHechoInputDTO inputDTO = new EdicionHechoInputDTO();
        inputDTO.setId(1L);
        inputDTO.setTitulo("Título editado");
        inputDTO.setDescripcion("Descripción editada");
        inputDTO.setCategoria("Categoria Original");
        inputDTO.setLatitud(-34.6037);
        inputDTO.setLongitud(-58.3816);
        inputDTO.setContenidosMultimedia(new ArrayList<>());

        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);

        // Fecha de carga de hace 10 días (fuera de la ventana de 7 días)
        Hecho hechoExistente = new Hecho("Título original", "Descripción original",
                "Categoria Original", new ArrayList<>(), ubicacion,
                TipoOrigen.CARGA_CONTRIBUYENTE, LocalDateTime.now().minusDays(10), 1L);
        hechoExistente.setId(1L);
        hechoExistente.setFechaDeCarga(LocalDateTime.now().minusDays(10));

        when(hechosRepository.findById(1L)).thenReturn(Optional.of(hechoExistente));

        // Act
        hechoService.editarHecho(inputDTO, 1L, "USER");

        // Assert - No debe guardar ni crear historial
        verify(hechoHistorialRepository, never()).save(any(HechoHistorial.class));
        verify(hechosRepository, never()).save(any(Hecho.class));
    }

    @Test
    public void testEliminarHecho() {
        // Arrange
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        Hecho hecho = new Hecho("Título", "Descripción", "Seguridad",
                new ArrayList<>(), ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE,
                LocalDateTime.now(), 1L);
        hecho.setId(1L);
        hecho.setEliminado(false);

        when(hechosRepository.findById(1L)).thenReturn(Optional.of(hecho));
        when(hechosRepository.save(any(Hecho.class))).thenReturn(hecho);

        // Act
        hechoService.eliminarHecho(1L, 1L, "USER");

        // Assert
        assertTrue(hecho.getEliminado());
        verify(hechosRepository, times(1)).save(hecho);
    }

    @Test
    public void testDevolverHechos() {
        // Arrange
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);

        Hecho hecho1 = new Hecho("Título 1", "Descripción 1", "Seguridad",
                new ArrayList<>(), ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE,
                LocalDateTime.now(), 1L);
        hecho1.setId(1L);

        Hecho hecho2 = new Hecho("Título 2", "Descripción 2", "Seguridad",
                new ArrayList<>(), ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE,
                LocalDateTime.now(), 1L);
        hecho2.setId(2L);

        List<Hecho> hechos = List.of(hecho1, hecho2);

        when(hechosRepository.buscarATodos()).thenReturn(hechos);

        // Act
        List<HechoOutputDTO> result = hechoService.devolverHechos();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Título 1", result.get(0).getTitulo());
        assertEquals(2L, result.get(1).getId());
        assertEquals("Título 2", result.get(1).getTitulo());
    }

    @Test
    public void testObtenerHechosPendientesDeValidacion() {
        // Arrange
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);

        Hecho hecho = new Hecho("Título pendiente", "Descripción pendiente",
                "Seguridad", new ArrayList<>(), ubicacion,
                TipoOrigen.CARGA_CONTRIBUYENTE, LocalDateTime.now(), 1L);
        hecho.setId(1L);
        hecho.setValidado(false);

        List<Hecho> hechosPendientes = List.of(hecho);

        when(hechosRepository.buscarPendientesValidacion()).thenReturn(hechosPendientes);

        // Act
        List<HechoOutputDTO> result = hechoService.obtenerHechosPendientesDeValidacion();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Título pendiente", result.get(0).getTitulo());
    }

    @Test
    public void testMapperContenidoMultimedia() {
        // Arrange
        ContenidoMultimediaDTO dto = new ContenidoMultimediaDTO();
        dto.setRuta("/ruta/imagen.jpg");
        dto.setTipo("IMAGEN");

        CreacionHechoInputDTO inputDTO = new CreacionHechoInputDTO();
        inputDTO.setTitulo("Test");
        inputDTO.setDescripcion("Test");
        inputDTO.setCategoria("Test");
        inputDTO.setLatitud(-34.6037);
        inputDTO.setLongitud(-58.3816);
        inputDTO.setFechaDelHecho(java.time.LocalDate.now());
        inputDTO.setContenidosMultimedia(List.of(dto));

        when(hechosRepository.save(any(Hecho.class))).thenAnswer(invocation -> {
            Hecho savedHecho = invocation.getArgument(0);
            assertNotNull(savedHecho.getContenidosMultimedia());
            assertEquals(1, savedHecho.getContenidosMultimedia().size());
            assertEquals("/ruta/imagen.jpg", savedHecho.getContenidosMultimedia().get(0).getRuta());
            assertEquals(TipoMultimedia.IMAGEN, savedHecho.getContenidosMultimedia().get(0).getTipo());
            return savedHecho;
        });

        // Act
        hechoService.crearHecho(inputDTO, 1L);

        // Assert
        verify(hechosRepository, times(1)).save(any(Hecho.class));
    }

    @Test
    public void testAprobarHecho() {
        // Arrange
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        Hecho hecho = new Hecho("Título", "Descripción", "Seguridad",
                new ArrayList<>(), ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE,
                LocalDateTime.now(), 1L);
        hecho.setId(1L);
        hecho.setValidado(false);

        when(hechosRepository.findById(1L)).thenReturn(Optional.of(hecho));
        when(hechosRepository.save(any(Hecho.class))).thenReturn(hecho);

        // Act
        hechoService.aprobarHecho(1L);

        // Assert
        assertTrue(hecho.getValidado());
        verify(hechosRepository, times(1)).findById(1L);
        verify(hechosRepository, times(1)).save(hecho);
    }

    @Test
    public void testAprobarHechoNoEncontrado() {
        // Arrange
        when(hechosRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> hechoService.aprobarHecho(999L));
        verify(hechosRepository, times(1)).findById(999L);
        verify(hechosRepository, never()).save(any(Hecho.class));
    }
}