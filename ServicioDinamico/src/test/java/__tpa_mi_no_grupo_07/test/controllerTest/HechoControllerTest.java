package __tpa_mi_no_grupo_07.test.controllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ServicioDinamico.controllers.HechoController;
import org.ServicioDinamico.models.dtos.input.CreacionHechoInputDTO;
import org.ServicioDinamico.models.dtos.input.EdicionHechoInputDTO;
import org.ServicioDinamico.models.dtos.output.HechoOutputDTO;
import org.ServicioDinamico.services.IHechoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class HechoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private IHechoService hechoService;

    @InjectMocks
    private HechoController hechoController;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(hechoController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules(); // Para soportar LocalDateTime
    }

    @Test
    public void testCrearHecho() throws Exception {
        // Arrange
        CreacionHechoInputDTO inputDTO = new CreacionHechoInputDTO();
        inputDTO.setTitulo("Título de prueba");
        inputDTO.setDescripcion("Descripción de prueba");
        inputDTO.setCategoriaId(1L);
        inputDTO.setLatitud(-34.6037);
        inputDTO.setLongitud(-58.3816);
        inputDTO.setFechaDelHecho(LocalDateTime.of(2025, 10, 5, 10, 0));
        inputDTO.setContenidosMultimedia(new ArrayList<>());

        doNothing().when(hechoService).crearHecho(any(CreacionHechoInputDTO.class));

        // Act & Assert
        mockMvc.perform(post("/hecho")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk());

        verify(hechoService, times(1)).crearHecho(any(CreacionHechoInputDTO.class));
    }

    @Test
    public void testEditarHecho() throws Exception {
        // Arrange
        EdicionHechoInputDTO inputDTO = new EdicionHechoInputDTO();
        inputDTO.setId(1L);
        inputDTO.setTitulo("Título editado");
        inputDTO.setDescripcion("Descripción editada");
        inputDTO.setCategoriaId(2L);
        inputDTO.setLatitud(-34.6037);
        inputDTO.setLongitud(-58.3816);
        inputDTO.setContenidosMultimedia(new ArrayList<>());

        doNothing().when(hechoService).editarHecho(any(EdicionHechoInputDTO.class));

        // Act & Assert
        mockMvc.perform(put("/hecho")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk());

        verify(hechoService, times(1)).editarHecho(any(EdicionHechoInputDTO.class));
    }

    @Test
    public void testEliminarHecho() throws Exception {
        // Arrange
        Long hechoId = 1L;
        doNothing().when(hechoService).eliminarHecho(anyLong());

        // Act & Assert
        mockMvc.perform(delete("/hechos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hechoId)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(hechoService, times(1)).eliminarHecho(hechoId);
    }

    @Test
    public void testDevolverHechos() throws Exception {
        // Arrange
        HechoOutputDTO hecho1 = new HechoOutputDTO();
        hecho1.setId(1L);
        hecho1.setTitulo("Título 1");
        hecho1.setDescripcion("Descripción 1");

        HechoOutputDTO hecho2 = new HechoOutputDTO();
        hecho2.setId(2L);
        hecho2.setTitulo("Título 2");
        hecho2.setDescripcion("Descripción 2");

        List<HechoOutputDTO> hechos = Arrays.asList(hecho1, hecho2);

        when(hechoService.devolverHechos()).thenReturn(hechos);

        // Act & Assert
        mockMvc.perform(get("/hechos/dinamica")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].titulo").value("Título 1"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].titulo").value("Título 2"));

        verify(hechoService, times(1)).devolverHechos();
    }

    @Test
    public void testDevolverHechosPendientesDeValidacion() throws Exception {
        // Arrange
        HechoOutputDTO hechoPendiente = new HechoOutputDTO();
        hechoPendiente.setId(1L);
        hechoPendiente.setTitulo("Título pendiente");
        hechoPendiente.setDescripcion("Descripción pendiente");

        List<HechoOutputDTO> hechosPendientes = Arrays.asList(hechoPendiente);

        when(hechoService.obtenerHechosPendientesDeValidacion()).thenReturn(hechosPendientes);

        // Act & Assert
        mockMvc.perform(get("/hechos/pendiente_validacion")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].titulo").value("Título pendiente"));

        verify(hechoService, times(1)).obtenerHechosPendientesDeValidacion();
    }

    @Test
    public void testAprobarHecho() throws Exception {
        // Arrange
        Long hechoId = 1L;
        doNothing().when(hechoService).aprobarHecho(anyLong());

        // Act & Assert
        mockMvc.perform(patch("/hecho/" + hechoId + "/aprobar")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(hechoService, times(1)).aprobarHecho(hechoId);
    }
}