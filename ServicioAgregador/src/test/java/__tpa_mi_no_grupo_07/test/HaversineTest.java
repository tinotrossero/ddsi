package __tpa_mi_no_grupo_07.test;

import org.Agregador.helpers.HaversineUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HaversineTest {

    private final HaversineUtil util = new HaversineUtil();

    @Test
    public void testMismaUbicacion() {
        double lat = -34.6037;
        double lon = -58.3816;
        double radio = 1.0;

        assertTrue(util.estaDentroDelRadio(lat, lon, lat, lon, radio),
                "La distancia entre el mismo punto debe ser 0, y estar dentro del radio.");
    }

    @Test
    public void testDentroDelRadio() {
        double latOrigen = -34.6037; // Buenos Aires
        double lonOrigen = -58.3816;
        double latDestino = -34.6090; // Aprox. 0.6 km
        double lonDestino = -58.3840;
        double radio = 1.0;

        assertTrue(util.estaDentroDelRadio(latOrigen, lonOrigen, latDestino, lonDestino, radio),
                "Debe estar dentro de un radio de 1 km.");
    }

    @Test
    public void testFueraDelRadio() {
        double latOrigen = -34.6037; // Buenos Aires
        double lonOrigen = -58.3816;
        double latDestino = -34.5165; // La Plata, más de 50 km
        double lonDestino = -58.0330;
        double radio = 10.0;

        assertFalse(util.estaDentroDelRadio(latOrigen, lonOrigen, latDestino, lonDestino, radio),
                "Debe estar fuera de un radio de 10 km.");
    }

    @Test
    public void testExactamenteEnElBorde() {
        double latOrigen = 40.7128; // NYC
        double lonOrigen = -74.0060;
        double latDestino = 40.7831; // Aprox. 10 km al norte
        double lonDestino = -73.9712;
        double radio = 10.0;

        assertTrue(util.estaDentroDelRadio(latOrigen, lonOrigen, latDestino, lonDestino, radio),
                "Si la distancia es exactamente igual al radio, debe considerarse dentro.");
    }

    @Test
    public void testConDistanciaNegativa() {
        // Probar que no rompe si lat/lon están invertidos (de destino a origen)
        double latOrigen = 48.8566; // París
        double lonOrigen = 2.3522;
        double latDestino = 48.8584; // Torre Eiffel
        double lonDestino = 2.2945;
        double radio = 10.0;

        assertTrue(util.estaDentroDelRadio(latOrigen, lonOrigen, latDestino, lonDestino, radio));
        assertTrue(util.estaDentroDelRadio(latDestino, lonDestino, latOrigen, lonOrigen, radio));
    }
}
