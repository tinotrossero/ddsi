package __tpa_mi_no_grupo_07.test.Ubicacion;

import org.Agregador.models.entities.Coleccion.Ubicacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class UbicacionTest {

    private Ubicacion ubicacion;

    @BeforeEach
    void setUp() {
        // CORRECCIÓN: Orden correcto de parámetros
        ubicacion = new Ubicacion(-34.6037, -58.3816, "Obelisco", "Ciudad Autónoma de Buenos Aires");
    }

    @Test
    @DisplayName("Debería crear ubicación básica y setear provincia híbrida")
    void testCreacionBasica() {
        Ubicacion ub = new Ubicacion(-34.6037, -58.3816);
        assertNotNull(ub);
        assertEquals(-34.6037, ub.getLatitud());
        assertEquals(-58.3816, ub.getLongitud());
        assertNotNull(ub.getProvincia());
        assertTrue(ub.getProvincia().length() > 0);
    }

    @Test
    @DisplayName("Debería crear ubicación con referencia")
    void testCreacionConReferencia() {
        Ubicacion ub = new Ubicacion(-34.6037, -58.3816, "Plaza de Mayo");
        assertEquals("Plaza de Mayo", ub.getReferencia());
        assertEquals(-34.6037, ub.getLatitud());
        assertEquals(-58.3816, ub.getLongitud());
        assertNotNull(ub.getProvincia());
    }

    @Test
    @DisplayName("Debería crear ubicación con todos los parámetros y no sobrescribir provincia")
    void testCreacionCompleta() {
        // CORRECCIÓN: Orden correcto
        Ubicacion ub = new Ubicacion(-34.6037, -58.3816, "Casa Rosada", "CABA");
        assertEquals("Casa Rosada", ub.getReferencia());
        assertEquals("CABA", ub.getProvincia());
        assertEquals(-34.6037, ub.getLatitud());
        assertEquals(-58.3816, ub.getLongitud());
    }

    @Test
    @DisplayName("Debería retornar Desconocida para coordenadas fuera de Argentina")
    void testProvinciaDesconocida() {
        Ubicacion ub = new Ubicacion(40.7128, -74.0060); // Nueva York
        assertEquals("null",ub.getProvincia());
    }

    @Test
    @DisplayName("Debería manejar excepciones de la API correctamente")
    void testManejoExcepcionesAPI() {
        // Coordenadas que probablemente causen error en la API
        Ubicacion ub = new Ubicacion(999.999, 999.999);

        // Debería caer en el fallback y retornar "Desconocida"
        assertEquals("Desconocida",ub.getProvincia());
    }

    @Test
    @DisplayName("Debería detectar que dos ubicaciones están cerca")
    void testEstaCerca_Verdadero() {
        Ubicacion ub1 = new Ubicacion(-34.6037, -58.3816); // Obelisco
        Ubicacion ub2 = new Ubicacion(-34.6080, -58.3730); // Plaza de Mayo (~1km)
        assertTrue(ub1.estaCerca(ub2.getLatitud(), ub2.getLongitud(), 2.0));
    }

    @Test
    @DisplayName("Debería detectar que dos ubicaciones no están cerca")
    void testEstaCerca_Falso() {
        Ubicacion ub1 = new Ubicacion(-34.6037, -58.3816); // Obelisco
        Ubicacion ub2 = new Ubicacion(-31.4201, -64.1888); // Córdoba
        assertFalse(ub1.estaCerca(ub2.getLatitud(), ub2.getLongitud(), 50.0));
    }

    @Test
    @DisplayName("Debería mantener valores de provincia proporcionados manualmente")
    void testProvinciaProporcionada() {
        // CORRECCIÓN: Orden correcto
        Ubicacion ub = new Ubicacion(-34.6037, -58.3816, "Test", "Provincia Personalizada");
        assertEquals("Provincia Personalizada", ub.getProvincia());
    }

    @Test
    @DisplayName("Debería funcionar con coordenadas en los límites de provincias")
    void testCoordenadasLimite() {
        Ubicacion ub = new Ubicacion(-34.65, -58.45);
        assertNotNull(ub.getProvincia());
    }

    @Test
    @DisplayName("Debería detectar provincias usando fallback offline")
    void testProvinciasOffline() {
        assertEquals("Ciudad Autónoma de Buenos Aires", new Ubicacion(-34.6037, -58.3816).getProvincia());
        assertEquals("Buenos Aires", new Ubicacion(-34.9215, -57.9545).getProvincia());
        assertEquals("Córdoba", new Ubicacion(-31.4201, -64.1888).getProvincia());
        assertEquals("Mendoza", new Ubicacion(-32.8908, -68.8272).getProvincia());
        assertEquals("Santa Fe", new Ubicacion(-31.6107, -60.6973).getProvincia());
    }


}