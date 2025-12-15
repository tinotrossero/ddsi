package __tpa_mi_no_grupo_07.test.entitiesTest;

import org.ServicioDinamico.models.entities.Hechos.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

//public class HechoHistorialTest {
//
//    @Test
//    public void testConstructorNoArgs() {
//        HechoHistorial historial = new HechoHistorial();
//        assertNotNull(historial);
//        assertNull(historial.getId());
//        assertNull(historial.getHecho());
//        assertNull(historial.getTitulo());
//        assertNull(historial.getDescripcion());
//        assertNull(historial.getFechaActualizacion());
//    }
//
//    @Test
//    public void testConstructorAllArgs() {
//        Categoria categoria = new Categoria("Seguridad");
//        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
//        LocalDateTime fecha = LocalDateTime.now();
//
//        Hecho hecho = new Hecho("Título original", "Descripción original",
//                                categoria, new ArrayList<>(), ubicacion,
//                                TipoOrigen.CARGA_CONTRIBUYENTE, fecha);
//
//        HechoHistorial historial = new HechoHistorial(1L, hecho, "Título editado",
//                                                       "Descripción editada", fecha);
//
//        assertNotNull(historial);
//        assertEquals(1L, historial.getId());
//        assertEquals(hecho, historial.getHecho());
//        assertEquals("Título editado", historial.getTitulo());
//        assertEquals("Descripción editada", historial.getDescripcion());
//        assertEquals(fecha, historial.getFechaActualizacion());
//    }
//
//    @Test
//    public void testSettersAndGetters() {
//        HechoHistorial historial = new HechoHistorial();
//
//        Categoria categoria = new Categoria("Tránsito");
//        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
//        LocalDateTime fecha = LocalDateTime.now();
//
//        Hecho hecho = new Hecho("Título", "Descripción", categoria,
//                                new ArrayList<>(), ubicacion,
//                                TipoOrigen.CARGA_CONTRIBUYENTE, fecha);
//
//        historial.setId(10L);
//        historial.setHecho(hecho);
//        historial.setTitulo("Nuevo título");
//        historial.setDescripcion("Nueva descripción");
//        historial.setFechaActualizacion(fecha);
//
//        assertEquals(10L, historial.getId());
//        assertEquals(hecho, historial.getHecho());
//        assertEquals("Nuevo título", historial.getTitulo());
//        assertEquals("Nueva descripción", historial.getDescripcion());
//        assertEquals(fecha, historial.getFechaActualizacion());
//    }
//}