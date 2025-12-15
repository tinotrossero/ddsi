package __tpa_mi_no_grupo_07.test;

import org.ServicioEstadisticas.models.repository.IHechoRepository;
import org.ServicioEstadisticas.services.IEstadisticaService;
import org.ServicioEstadisticas.services.impl.EstadisticaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EstadisticaTest {

    @Mock
    private IHechoRepository hechoRepository;

    @InjectMocks
    private EstadisticaService estadisticaService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void obtenerCategoriaConMasHechos(){
        when(hechoRepository.obtenerCategoriaConMasHechos()).thenReturn("SALUD");

        String categoria = estadisticaService.obtenerCategoriaConMasHechos();

        assertNotNull(categoria);
        assertEquals("SALUD", categoria);
        verify(hechoRepository, times(1)).obtenerCategoriaConMasHechos();
    }

    @Test
    void obtenerProvinciaConMasHechosPorColeccion(){
        when(hechoRepository.obtenerProvinciaConMasHechos("POLICIA")).thenReturn("Buenos Aires");

        String provincia = estadisticaService.obtenerProvinciaConMasHechos("POLICIA");

        assertNotNull(provincia);
        assertEquals("Buenos Aires", provincia);
        verify(hechoRepository, times(1)).obtenerProvinciaConMasHechos("POLICIA");
    }

    @Test
    void obtenerProvinciaConMasHechosPorCategoria(){
        when(hechoRepository.obtenerProvinciaConMasHechosPorCategoria("SALUD")).thenReturn("CABA");

        String provincia = estadisticaService.obtenerProvinciaConMasHechosPorCategoria("SALUD");

        assertNotNull(provincia);
        assertEquals("CABA", provincia);
        verify(hechoRepository, times(1)).obtenerProvinciaConMasHechosPorCategoria("SALUD");
    }

    @Test
    void obtenerHoraConMasHechosPorCategoria(){
        when(hechoRepository.obtenerHoraConMasHechosPorCategoria("SALUD")).thenReturn(14);

        Integer hora = estadisticaService.obtenerHoraConMasHechosPorCategoria("SALUD");

        assertNotNull(hora);
        assertEquals(14, hora);
        assertTrue(hora >= 0 && hora <= 23);
        verify(hechoRepository, times(1)).obtenerHoraConMasHechosPorCategoria("SALUD");
    }


}
