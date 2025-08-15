package __tpa_mi_no_grupo_07.test.Filtrado;


import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioCategoria;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioCompuesto;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioTitulo;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FiltradoTest {

    Categoria caidaAeronave = new Categoria("Caída de Aeronave");
    Categoria accidenteMaquinariaIndustrial = new Categoria("");
    Categoria accidenteEnPasoANivel = new Categoria("");
    Categoria derrumbeObraEnConstruccion = new Categoria("");
    Fuente fuenteDummy = new Fuente("Dummy", TipoFuente.ESTATICA, "dummy/dummy.csv");

    Hecho caidaAvionOlavarria = new Hecho("Caída de aeronave impacta en Olavarría",
            "Descripción caída de Aeronave en Olavarria.",
            caidaAeronave,
            new Ubicacion(-36.868375, -60.343297),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2001, 11, 29).atStartOfDay(),
            fuenteDummy
    );
    Hecho accidenteMaqIndustrial = new Hecho("Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
            "Descripción accidente máquina industrial en Neuquén.",
            accidenteMaquinariaIndustrial,
            new Ubicacion(-37.345571, -70.241485),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2001, 8, 16).atStartOfDay(),
            fuenteDummy
    );
    Hecho caidaAvionStaFe = new Hecho("Caída de aeronave impacta en Venado Tuerto, Santa Fe",
            "Descripción caída de Aeronave en Santa Fé.",
            caidaAeronave,
            new Ubicacion(-33.768051, -61.921032),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2008, 8, 8).atStartOfDay(),
            fuenteDummy
    );
    Hecho accPasoNivelPehuajo = new Hecho("Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aires",
            "Descripción de accidente en paso a nivel en Pehuajó.",
            accidenteEnPasoANivel ,
            new Ubicacion(-35.855811, -61.940589),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2020, 1, 27).atStartOfDay(),
            fuenteDummy
    );
    Hecho derrumbeEnRoqueSPenia = new Hecho("Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
            "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio.",
            derrumbeObraEnConstruccion,
            new Ubicacion(-26.780008, -60.458782),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2016, 6, 4).atStartOfDay(),
            fuenteDummy
    );
    List<Hecho> listaDeHechos = new ArrayList<>();
    List<Long> hechosId = new ArrayList<>();
    Coleccion laColeccion;

    CriterioTitulo criterioTitulo = new CriterioTitulo("Un titulo");
    CriterioCategoria criterioCategoria = new CriterioCategoria(caidaAeronave);
    CriterioCompuesto criterioCompuesto = new CriterioCompuesto();

    @BeforeEach
    void setUp() {

        this.listaDeHechos.add(caidaAvionStaFe);
        hechosId.add(caidaAeronave.getId());
        this.listaDeHechos.add(derrumbeEnRoqueSPenia);
        hechosId.add(accPasoNivelPehuajo.getId());
        this.listaDeHechos.add(accPasoNivelPehuajo);
        hechosId.add(accPasoNivelPehuajo.getId());
        this.listaDeHechos.add(caidaAvionOlavarria);
        hechosId.add(derrumbeEnRoqueSPenia.getId());
        this.listaDeHechos.add(accidenteMaqIndustrial);
        hechosId.add(derrumbeEnRoqueSPenia.getId());
        criterioCompuesto.addCriterio(criterioCategoria);
        criterioCompuesto.addCriterio(criterioTitulo);

        //Un admin crea la colección
        this.laColeccion = new Coleccion("Hechos 2000/10",
                "Aquí se encuentran los hechos de la decada 2000/10",
                hechosId,
                criterioCompuesto);

    }

    @Test
    public void testFiltrado(){
        //criterioCompuesto.addCriterio(criterioCategoria);
        //criterioCompuesto.addCriterio(criterioTitulo);

        Assertions.assertEquals(0,  laColeccion.filtrado(criterioCompuesto).size());

    }
}