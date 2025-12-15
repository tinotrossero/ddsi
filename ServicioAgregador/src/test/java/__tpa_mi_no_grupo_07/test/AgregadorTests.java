package __tpa_mi_no_grupo_07.test;

import org.Agregador.Application;
import org.Agregador.controllers.DinamicaController;
import org.Agregador.controllers.EstaticaController;
import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.HechoDinamicoDTO;
import org.Agregador.models.dtos.input.HechoEstaticoDTO;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.repository.ICategoriaRepository;
import org.Agregador.models.repository.IColeccionesRepository;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.services.IAServiceDinamica;
import org.Agregador.services.IAServiceEstatica;
import org.Agregador.services.impl.AgregadorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@SpringBootTest(classes = Application.class)

public class AgregadorTests {
    @Autowired
    IColeccionesRepository coleccionesRepository;
    @Autowired
    ICategoriaRepository categoriaRepository;
    @Autowired
    NormalizadorStrings normalizador;
    @Autowired
    IHechoRepository hechoRepository;
    @Autowired
    IFuenteRepository fuenteRepository;
    @Autowired
    IAServiceEstatica serviceEstatica;
    @Autowired
    IAServiceDinamica serviceDinamica;
    @Autowired
    AgregadorService agregador;
    @Autowired
    EstaticaController estaticaController;
    @Autowired
    DinamicaController dinamicaController;


    @Test
    void pedirHechosEstatica(){
        List<HechoEstaticoDTO> hechosDTO = estaticaController.pedirHechos().block();
        assertNotNull(hechosDTO);

        HechoEstaticoDTO unDto = hechosDTO.stream().filter(dto -> dto.getId() == Integer.toUnsignedLong(1)).findFirst().orElse(null);
        assertNotNull(unDto);
        assertEquals(1, unDto.getId());
    }

    @Test
    void pedirHechosDinamica(){
        List<HechoDinamicoDTO> hechosDTO = dinamicaController.pedirHechos().block();
        assertNotNull(hechosDTO);

        HechoDinamicoDTO unDto = hechosDTO.stream().filter(dto -> dto.getId() == Integer.toUnsignedLong(1)).findFirst().orElse(null);
        assertNotNull(unDto);
        assertEquals(1, unDto.getId());
    }

    @Test
    void refrescarColecciones(){
        agregador.refrescarColecciones().block();
        List<Hecho> hechos = hechoRepository.findAll();
        System.out.println("Repo en Test: " + hechoRepository.hashCode());
        for(Hecho hecho : hechos){
            System.out.println("Id del Hecho: " + hecho.getId());
        }

        assertFalse(hechos.isEmpty());
        assertTrue(hechos.size() > 10);
    }



}
