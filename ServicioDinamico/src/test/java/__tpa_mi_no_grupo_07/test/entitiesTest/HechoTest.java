package __tpa_mi_no_grupo_07.test.entitiesTest;

import org.ServicioDinamico.models.entities.Hechos.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class HechoTest {

    @Test
    public void testConstructorNoArgs() {
        Hecho hecho = new Hecho();
        assertNotNull(hecho);
        assertNull(hecho.getId());
        assertNull(hecho.getTitulo());
        assertNull(hecho.getDescripcion());
    }

    @Test
    public void testConstructorAllArgs() {
        Categoria categoria = new Categoria("Seguridad");
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        LocalDateTime fecha = LocalDateTime.now();
        List<ContenidoMultimedia> contenidos = new ArrayList<>();
        List<Etiqueta> etiquetas = new ArrayList<>();

        Hecho hecho = new Hecho(1L, "Título", "Descripción", categoria, contenidos,
                                ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE, fecha, fecha);

        assertNotNull(hecho);
        assertEquals(1L, hecho.getId());
        assertEquals("Título", hecho.getTitulo());
        assertEquals("Descripción", hecho.getDescripcion());
        assertEquals(categoria, hecho.getCategoria());
        assertEquals(ubicacion, hecho.getUbicacion());
        assertEquals(TipoOrigen.CARGA_CONTRIBUYENTE, hecho.getOrigen());
        assertEquals(fecha, hecho.getFechaDelHecho());
        assertEquals(fecha, hecho.getFechaDeCarga());
    }

    @Test
    public void testConstructorConIdSinFechaCarga() {
        Categoria categoria = new Categoria("Tránsito");
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        LocalDateTime fechaHecho = LocalDateTime.now();
        List<ContenidoMultimedia> contenidos = new ArrayList<>();

        Hecho hecho = new Hecho(2L, "Accidente", "Descripción del accidente",
                                categoria, contenidos, ubicacion,
                                TipoOrigen.CARGA_CONTRIBUYENTE, fechaHecho);

        assertNotNull(hecho);
        assertEquals(2L, hecho.getId());
        assertEquals("Accidente", hecho.getTitulo());
        assertNotNull(hecho.getFechaDeCarga());
        assertFalse(hecho.getValidado());
        assertFalse(hecho.getEliminado());
        assertFalse(hecho.getProcesado());
    }

    @Test
    public void testConstructorSinId() {
        Categoria categoria = new Categoria("Medio Ambiente");
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        LocalDateTime fechaHecho = LocalDateTime.now();
        List<ContenidoMultimedia> contenidos = new ArrayList<>();

        Hecho hecho = new Hecho("Contaminación", "Descripción", categoria,
                                contenidos, ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE,
                                fechaHecho);

        assertNotNull(hecho);
        assertNull(hecho.getId());
        assertEquals("Contaminación", hecho.getTitulo());
        assertNotNull(hecho.getFechaDeCarga());
        assertNotNull(hecho.getEtiqueta());
        assertEquals(0, hecho.getEtiqueta().size());
    }

    @Test
    public void testSettersAndGetters() {
        Hecho hecho = new Hecho();
        Categoria categoria = new Categoria("Salud");
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        LocalDateTime fecha = LocalDateTime.now();

        hecho.setId(5L);
        hecho.setTitulo("Hospital");
        hecho.setDescripcion("Descripción hospital");
        hecho.setCategoria(categoria);
        hecho.setUbicacion(ubicacion);
        hecho.setFechaDelHecho(fecha);
        hecho.setFechaDeCarga(fecha);
        hecho.setOrigen(TipoOrigen.CARGA_CONTRIBUYENTE);
        hecho.setValidado(true);
        hecho.setEliminado(false);
        hecho.setProcesado(true);

        assertEquals(5L, hecho.getId());
        assertEquals("Hospital", hecho.getTitulo());
        assertEquals("Descripción hospital", hecho.getDescripcion());
        assertEquals(categoria, hecho.getCategoria());
        assertEquals(ubicacion, hecho.getUbicacion());
        assertEquals(fecha, hecho.getFechaDelHecho());
        assertTrue(hecho.getValidado());
        assertFalse(hecho.getEliminado());
        assertTrue(hecho.getProcesado());
    }
}