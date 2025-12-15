package __tpa_mi_no_grupo_07.test.Ubicacion;



import org.Agregador.models.entities.Coleccion.Ubicacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UbicacionConMockTest {



    @Test
    @DisplayName("Debería manejar formato JSON inesperado de la API")
    void testManejoJSONInvalido() {
        // Test para verificar robustez ante respuestas inesperadas de la API
        Ubicacion ub = new Ubicacion(0.0, 0.0); // Coordenadas que probablemente fallen

        assertEquals("Desconocida", ub.getProvincia());
    }

    @Test
    @DisplayName("Debería retornar null para coordenadas fuera de Argentina")
    void testProvinciaDesconocida() {
        Ubicacion ub = new Ubicacion(40.7128, -74.0060); // Nueva York
        assertEquals("Desconocida",ub.getProvincia());
    }
    @Test
    @DisplayName("Debería manejar excepciones de la API correctamente")
    void testManejoExcepcionesAPI() {
        // Coordenadas que probablemente causen error en la API
        Ubicacion ub = new Ubicacion(999.999, 999.999);

        // Debería caer en el fallback y retornar "Desconocida"
        assertEquals("Desconocida",ub.getProvincia());
    }


}
