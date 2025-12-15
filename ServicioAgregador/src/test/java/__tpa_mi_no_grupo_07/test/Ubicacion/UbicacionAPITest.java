package __tpa_mi_no_grupo_07.test.Ubicacion;


import org.Agregador.models.entities.Coleccion.Ubicacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UbicacionAPITest {

    @Test
    @DisplayName("Debería manejar excepciones de la API correctamente")
    void testManejoExcepcionesAPI() {
        // Coordenadas que probablemente causen error en la API
        Ubicacion ub = new Ubicacion(999.999, 999.999);

        // Debería caer en el fallback y retornar "Desconocida"
        assertEquals("Desconocida",ub.getProvincia());
    }

    @Test
    @DisplayName("Debería funcionar con coordenadas válidas pero remotas")
    void testCoordenadasRemotas() {
        Ubicacion ub = new Ubicacion(-51.6226, -69.2181); // Río Gallegos, Santa Cruz

        assertEquals("Santa Cruz", ub.getProvincia());
    }


    @Test
    @DisplayName("Debería detectar provincia Tierra del Fuego")
    void testTierraDelFuego() {
        Ubicacion ub = new Ubicacion(-54.8019, -68.3030); // Ushuaia

        assertEquals("Tierra del Fuego, Antártida e Islas del Atlántico Sur", ub.getProvincia());
    }

    @Test
    @DisplayName("Debería detectar provincia Misiones")
    void testProvinciaMisiones() {
        Ubicacion ub = new Ubicacion(-27.3671, -55.8961); // Posadas

        assertEquals("Misiones", ub.getProvincia());
    }

    @Test
    @DisplayName("Debería funcionar con distancias muy pequeñas")
    void testDistanciasMuyPequenas() {
        Ubicacion ub1 = new Ubicacion(-34.6037, -58.3816);
        Ubicacion ub2 = new Ubicacion(-34.603701, -58.381601); // ~1 metro de diferencia

        assertTrue(ub1.estaCerca(ub2.getLatitud(), ub2.getLongitud(), 0.1));
    }

    @Test
    @DisplayName("Debería detectar provincia Salta")
    void testProvinciaSalta() {
        Ubicacion ub = new Ubicacion(-24.7859, -65.4117); // Salta capital

        assertEquals("Salta", ub.getProvincia());
    }

    @Test
    @DisplayName("Debería detectar provincia Jujuy")
    void testProvinciaJujuy() {
        Ubicacion ub = new Ubicacion(-24.1858, -65.2995); // San Salvador de Jujuy

        assertEquals("Jujuy", ub.getProvincia());
    }
}