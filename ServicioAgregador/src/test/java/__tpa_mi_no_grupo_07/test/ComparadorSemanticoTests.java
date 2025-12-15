package __tpa_mi_no_grupo_07.test;

import org.Agregador.helpers.IgualdadDeHechos.ComparadorSemanticoDeHechos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class ComparadorSemanticoTests {

    private org.Agregador.helpers.IgualdadDeHechos.ComparadorSemanticoDeHechos comparador;

    @BeforeEach
    public void setUp() {
        comparador = new org.Agregador.helpers.IgualdadDeHechos.ComparadorSemanticoDeHechos();
    }


    @Test
    public void testTitulosDiferentesEventos() {
        String titulo1 = "Incendio en fabrica de muebles en Villa Lugano";
        String titulo2 = "Inundación en barrio de La Boca tras tormenta";

        assertFalse(comparador.sonHechosRelacionados(titulo1, titulo2),
                "Eventos completamente diferentes (incendio vs inundación) deben dar negativo");

        double similitud = comparador.calcularSimilitud(titulo1, titulo2);
        assertTrue(similitud < 0.3,
                "La similitud entre eventos distintos debería ser muy baja");
    }

    @Test
    public void testTitulosDiferentesLugares() {
        String titulo1 = "Accidente de tránsito en Avenida Rivadavia";
        String titulo2 = "Choque automovilístico en Autopista 25 de Mayo";

        assertFalse(comparador.sonHechosRelacionados(titulo1, titulo2),
                "Eventos similares en lugares completamente diferentes deben dar negativo");
    }

    @Test
    public void testTitulosTotalmenteDiferentes() {
        String titulo1 = "Incendio en fábrica textil";
        String titulo2 = "Inundación en barrio residencial";

        assertFalse(comparador.sonHechosRelacionados(titulo1, titulo2));
        double similitud = comparador.calcularSimilitud(titulo1, titulo2);
        assertTrue(similitud < 0.3, "Similitud fue: " + similitud);
    }

    @Test
    public void testTitulosCasiIguales() {
        String titulo1 = "Incendio forestal en el parque nacional";
        String titulo2 = "Incendio forestal en parque nacional";

        assertTrue(comparador.sonHechosRelacionados(titulo1, titulo2));
        assertTrue(comparador.calcularSimilitud(titulo1, titulo2) > 0.8);
    }

    @Test
    public void testTitulosMismoHechoPalabrasClave() {
        String titulo1 = "Accidente de tránsito en avenida principal";
        String titulo2 = "Accidente vehicular en la avenida principal";

        assertTrue(comparador.sonHechosRelacionados(titulo1, titulo2));
    }

    @Test
    public void testTitulosSimilaresOrdenDiferente() {
        String titulo1 = "Evacuación por inundación en zona costera";
        String titulo2 = "Inundación en zona costera provoca evacuación";

        assertTrue(comparador.sonHechosRelacionados(titulo1, titulo2));
    }

    @Test
    public void testTitulosParcialmenteSimilares() {
        String titulo1 = "Tormenta eléctrica causa apagones";
        String titulo2 = "Tormenta de nieve afecta transporte";

        // Debería fallar porque aunque comparten "tormenta" son eventos diferentes
        assertFalse(comparador.sonHechosRelacionados(titulo1, titulo2));
    }

    @Test
    public void testDerrumbeVsColapso() {
        // 🔥 USAR COMPARADOR CON UMBRAL MÁS BAJO (0.5) para este caso con sinónimos
        ComparadorSemanticoDeHechos comparador = new ComparadorSemanticoDeHechos(0.5, 3, 0.3);

        String titulo1 = "Derrumbe de edificio en el centro histórico";
        String titulo2 = "Edificio colapsado en zona del centro histórico";

        double score = comparador.calcularSimilitud(titulo1, titulo2);
        boolean relacionados = comparador.sonHechosRelacionados(titulo1, titulo2);

        System.out.println("Score derrumbe vs colapso: " + score);
        System.out.println("Relacionados: " + relacionados);

        // Con sinónimos, debería detectar que "derrumbe" y "colapso" son similares
        assertTrue(score > 0.5, "Score debería ser > 0.5 con sinónimos, fue: " + score);
        assertTrue(relacionados, "Deberían ser relacionados por sinónimos");
    }
    @Test
    public void testSinonimosAutomovil() {
        // 🔥 USAR COMPARADOR CON UMBRAL MÁS BAJO (0.5) para este caso con sinónimos
        ComparadorSemanticoDeHechos comparador = new ComparadorSemanticoDeHechos(0.5, 3, 0.3);

        String titulo1 = "Accidente de coche en la autopista";
        String titulo2 = "Choque de automóvil en la carretera";

        double score = comparador.calcularSimilitud(titulo1, titulo2);
        boolean relacionados = comparador.sonHechosRelacionados(titulo1, titulo2);

        System.out.println("Score coche vs automóvil: " + score);
        System.out.println("Relacionados: " + relacionados);

        assertTrue(relacionados, "Debería detectar sinónimos de vehículos");
    }
}