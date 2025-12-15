package __tpa_mi_no_grupo_07.test.entitiesTest;

import org.ServicioDinamico.models.entities.Hechos.Etiqueta;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EtiquetaTest {

    @Test
    public void testConstructorNoArgs() {
        Etiqueta etiqueta = new Etiqueta();
        assertNotNull(etiqueta);
        assertNull(etiqueta.getId());
        assertNull(etiqueta.getNombre());
    }

    @Test
    public void testConstructorAllArgs() {
        Etiqueta etiqueta = new Etiqueta(1L, "Seguridad");
        assertNotNull(etiqueta);
        assertEquals(1L, etiqueta.getId());
        assertEquals("Seguridad", etiqueta.getNombre());
    }

    @Test
    public void testSettersAndGetters() {
        Etiqueta etiqueta = new Etiqueta();

        etiqueta.setId(5L);
        etiqueta.setNombre("Tránsito");

        assertEquals(5L, etiqueta.getId());
        assertEquals("Tránsito", etiqueta.getNombre());
    }
}