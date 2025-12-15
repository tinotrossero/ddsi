package __tpa_mi_no_grupo_07.test.entitiesTest;

import org.ServicioDinamico.models.entities.Hechos.ContenidoMultimedia;
import org.ServicioDinamico.models.entities.Hechos.TipoMultimedia;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ContenidoMultimediaTest {

    @Test
    public void testConstructorNoArgs() {
        ContenidoMultimedia contenido = new ContenidoMultimedia();
        assertNotNull(contenido);
        assertNull(contenido.getId());
        assertNull(contenido.getRuta());
        assertNull(contenido.getTipo());
    }

    @Test
    public void testConstructorAllArgs() {
        ContenidoMultimedia contenido = new ContenidoMultimedia(1L, "/ruta/foto.jpg", TipoMultimedia.IMAGEN);
        assertNotNull(contenido);
        assertEquals(1L, contenido.getId());
        assertEquals("/ruta/foto.jpg", contenido.getRuta());
        assertEquals(TipoMultimedia.IMAGEN, contenido.getTipo());
    }

    @Test
    public void testSettersAndGetters() {
        ContenidoMultimedia contenido = new ContenidoMultimedia();

        contenido.setId(3L);
        contenido.setRuta("/ruta/video.mp4");
        contenido.setTipo(TipoMultimedia.VIDEO);

        assertEquals(3L, contenido.getId());
        assertEquals("/ruta/video.mp4", contenido.getRuta());
        assertEquals(TipoMultimedia.VIDEO, contenido.getTipo());
    }
}