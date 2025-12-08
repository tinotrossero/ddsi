package __tpa_mi_no_grupo_07.test;

import org.ServicioProxy.models.entities.Fuentes.AdapterImportadorProxyCatedra;
import org.ServicioProxy.models.entities.Fuentes.Fuente;
import org.ServicioProxy.models.entities.Fuentes.ImportadorFuente;
import org.ServicioProxy.models.entities.Fuentes.ImportadorProxyCatedra;
import org.ServicioProxy.models.repository.IFuenteRepository;
import org.ServicioProxy.models.repository.IHechoRepository;
import org.ServicioProxy.services.IFuenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import __tpa_mi_no_grupo_07.Application;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = Application.class)
class ApplicationTests {

    @Autowired
    private IFuenteService fuenteService;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IFuenteRepository fuenteRepository;

    
    @Test
    void contextLoads() {
        assertNotNull(fuenteService);
        assertNotNull(hechoRepository);
    }
    
    @Test
    void testImportarHechosDeFuente() {
        // Crear una fuente de prueba
        Fuente fuente = new Fuente("test", "https://api-ddsi.disilab.ar/public");
        fuenteRepository.guardar(fuente);
        
        // Configurar el adaptador de importación
        ImportadorProxyCatedra importadorProxy = new ImportadorProxyCatedra(fuente.getRuta());
        ImportadorFuente importadorAdapter = new AdapterImportadorProxyCatedra(importadorProxy);
        fuente.setImportadorAdapter(importadorAdapter);
        
        // Importar hechos
        fuenteService.importarHechosDeFuente(fuente);
        
        // Verificar resultados
        assertNotNull(hechoRepository.buscarATodos());
        assertFalse(hechoRepository.buscarATodos().isEmpty());
    }

}
