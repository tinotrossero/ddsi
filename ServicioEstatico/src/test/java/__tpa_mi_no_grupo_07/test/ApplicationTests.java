package __tpa_mi_no_grupo_07.test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import __tpa_mi_no_grupo_07.Application;
import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.*;
import __tpa_mi_no_grupo_07.models.repository.impl.HechoRepository;
import __tpa_mi_no_grupo_07.services.impl.FuenteService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = Application.class)
class ApplicationTests {

    @Autowired
    private FuenteService fuenteService;

    @Autowired
    private HechoRepository hechoRepository;

    @Test
    void contextLoads() {
        assertNotNull(fuenteService);
        assertNotNull(hechoRepository);
    }

    @Test
    void testImportarHechosDeFuente() {
        // Crear una fuente de prueba
        Fuente fuente = new Fuente("test", TipoFuente.ESTATICA, "F:/DdS/2025-tpa-mi-no-grupo-07/ServicioEstatico/ArchivosFuentesEstaticas/desastres_naturales_argentina.csv");

        // Configurar el adaptador de importación
        ImportadorFuente importadorAdapter = new AdapterImportadorCSV();
        fuente.setImportadorAdapter(importadorAdapter);

        // Importar hechos
        fuenteService.importarHechosDeFuente(fuente);

        // Verificar resultados
        assertNotNull(hechoRepository.buscarATodos());
        assertFalse(hechoRepository.buscarATodos().isEmpty());
    }
}
