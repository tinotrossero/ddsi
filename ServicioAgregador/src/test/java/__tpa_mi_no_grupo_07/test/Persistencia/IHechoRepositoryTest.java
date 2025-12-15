package _tpa_mi_no_grupo_07.test.Persistencia;

import org.Agregador.Application;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.repository.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = Application.class)
public class IHechoRepositoryTest {

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private IFuenteRepository fuenteRepository;

    @Autowired
    private IEtiquetaRepository etiquetaRepository;

    @Autowired
    private IContenidoMultimediaRepository contenidoRepository;

    @BeforeAll
    static void limpiarBaseDeDatosUnaSolaVez(
            @Autowired IHechoRepository hechoRepo,
            @Autowired IEtiquetaRepository etiquetaRepo,
            @Autowired IContenidoMultimediaRepository contenidoRepo,
            @Autowired IFuenteRepository fuenteRepo,
            @Autowired ICategoriaRepository categoriaRepo) {

        // Limpiar en el orden correcto para evitar problemas de FK
        hechoRepo.deleteAll();
        etiquetaRepo.deleteAll();
        contenidoRepo.deleteAll();
        fuenteRepo.deleteAll();
        categoriaRepo.deleteAll();
    }

    @Test
    @Rollback(false) // Los datos PERSISTIRÁN en la base después del test
    void testFindByEliminadoFalse() {
        // Given - Crear datos desde cero
        Categoria categoria = categoriaRepository.save(new Categoria("Incidente Vial"));
        Fuente fuente = fuenteRepository.save(new Fuente(TipoFuente.DINAMICA, 1001L));

        // Ubicaciones DIFERENTES para cada hecho
        Ubicacion ubicacion1 = new Ubicacion(-34.6118, -58.4173, "Av. 9 de Julio 1");
        Ubicacion ubicacion2 = new Ubicacion(-34.6119, -58.4174, "Av. 9 de Julio 2");
        Ubicacion ubicacion3 = new Ubicacion(-34.6120, -58.4175, "Av. 9 de Julio 3");

        Hecho hecho1 = crearHecho(1001L, "Hecho 1", categoria, ubicacion1, fuente, false);
        Hecho hecho2 = crearHecho(1002L, "Hecho 2", categoria, ubicacion2, fuente, true);
        Hecho hecho3 = crearHecho(1003L, "Hecho 3", categoria, ubicacion3, fuente, false);

        hechoRepository.save(hecho1);
        hechoRepository.save(hecho2);
        hechoRepository.save(hecho3);

        // When
        List<Hecho> resultados = hechoRepository.findByEliminadoFalse();

        // Then - Verificar que solo encuentra los 2 no eliminados
        assertThat(resultados).hasSize(2);
        assertThat(resultados).extracting(Hecho::getTitulo)
                .containsExactlyInAnyOrder("Hecho 1", "Hecho 3");
    }

    @Test
    @Rollback(false) // Los datos PERSISTIRÁN en la base después del test
    void testFindByIdAndEliminadoFalse() {
        // Given
        Categoria categoria = categoriaRepository.save(new Categoria("Accidente"));
        Fuente fuente = fuenteRepository.save(new Fuente(TipoFuente.ESTATICA, "dataset.csv"));
        Ubicacion ubicacion = new Ubicacion(-34.6000, -58.4000, "Microcentro Único");

        Hecho hecho = crearHecho(2001L, "Hecho Activo", categoria, ubicacion, fuente, false);
        Hecho hechoGuardado = hechoRepository.save(hecho);

        // When
        Optional<Hecho> resultado = hechoRepository.findByIdAndEliminadoFalse(hechoGuardado.getId());

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getTitulo()).isEqualTo("Hecho Activo");
        assertThat(resultado.get().getEliminado()).isFalse();
    }



    private Hecho crearHecho(Long idExterno, String titulo, Categoria categoria,
                             Ubicacion ubicacion, Fuente fuente, boolean eliminado) {
        Hecho hecho = new Hecho(
                idExterno,
                titulo,
                "Descripción del hecho " + titulo,
                categoria,
                ubicacion,
                TipoOrigen.CARGA_DATASET,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now(),
                LocalDateTime.now(),
                fuente
        );
        hecho.setEliminado(eliminado);
        return hecho;
    }
}