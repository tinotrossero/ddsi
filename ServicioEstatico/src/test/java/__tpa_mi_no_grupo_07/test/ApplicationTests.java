package __tpa_mi_no_grupo_07.test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import __tpa_mi_no_grupo_07.Application;
import org.ServicioEstatico.models.repository.IHechoRepository;
import org.ServicioEstatico.services.impl.FuenteService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = Application.class)
class ApplicationTests {

    @Autowired
    private FuenteService fuenteService;

    @Autowired
    private IHechoRepository hechoRepository;

    @Test
    void contextLoads() {
        assertNotNull(fuenteService);
        assertNotNull(hechoRepository);
    }

    @Test
    void testImportarHechosDeFuente() {
        // Crear una fuente de prueba
        fuenteService.cargarFuente("Fuente de Prueba", "C:/Users/ignac/IdeaProjects/2025-tpa-mi-no-grupo-07/ServicioEstatico/ArchivosFuentesEstaticas/test_estatica.csv");

        // Verificar resultados
        assertNotNull(hechoRepository.findAll());
        assertFalse(hechoRepository.findAll().isEmpty());
    }
}
