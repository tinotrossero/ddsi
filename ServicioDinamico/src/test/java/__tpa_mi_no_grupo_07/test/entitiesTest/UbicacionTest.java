package __tpa_mi_no_grupo_07.test.entitiesTest;

import org.ServicioDinamico.models.entities.Hechos.Ubicacion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UbicacionTest {

    @Test
    public void testConstructorConCoordenadas() {
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        assertNotNull(ubicacion);
        assertEquals(-34.6037, ubicacion.getLatitud());
        assertEquals(-58.3816, ubicacion.getLongitud());
        assertNull(ubicacion.getReferencia());
    }

    @Test
    public void testSettersAndGetters() {
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);

        ubicacion.setReferencia("Obelisco, Buenos Aires");
        ubicacion.setLatitud(-34.6037);
        ubicacion.setLongitud(-58.3816);

        assertEquals("Obelisco, Buenos Aires", ubicacion.getReferencia());
        assertEquals(-34.6037, ubicacion.getLatitud());
        assertEquals(-58.3816, ubicacion.getLongitud());
    }

    @Test
    public void testSetReferencia() {
        Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
        ubicacion.setReferencia("Plaza de Mayo");

        assertEquals("Plaza de Mayo", ubicacion.getReferencia());
    }
}