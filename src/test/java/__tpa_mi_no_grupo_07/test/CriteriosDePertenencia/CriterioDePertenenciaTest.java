package __tpa_mi_no_grupo_07.test.CriteriosDePertenencia;


import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioCategoria;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioCompuesto;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioFecha;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;



public class CriterioDePertenenciaTest {

    Categoria caidaAeronave = new Categoria("Caída de Aeronave");
    Categoria accidenteMaquinariaIndustrial = new Categoria("");
    Categoria accidenteEnPasoANivel = new Categoria("");
    Categoria derrumbeObraEnConstruccion = new Categoria("");

    Hecho caidaAvionOlavarria = new Hecho(Long.valueOf(3),"Caída de aeronave impacta en Olavarría",
            "Descripción caída de Aeronave en Olavarria.",
            caidaAeronave,
            new Ubicacion(-36.868375, -60.343297),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2001, 11, 29).atStartOfDay()
    );
    Hecho accidenteMaqIndustrial = new Hecho(Long.valueOf(2),"Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
            "Descripción accidente máquina industrial en Neuquén.",
            accidenteMaquinariaIndustrial,
            new Ubicacion(-37.345571, -70.241485),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2001, 8, 16).atStartOfDay()
    );
    Hecho caidaAvionStaFe = new Hecho(Long.valueOf(1), "Caída de aeronave impacta en Venado Tuerto, Santa Fe",
            "Descripción caída de Aeronave en Santa Fé.",
            caidaAeronave,
            new Ubicacion(-33.768051, -61.921032),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2008, 8, 8).atStartOfDay()
    );
    Hecho accPasoNivelPehuajo = new Hecho(Long.valueOf(4),"Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aires",
            "Descripción de accidente en paso a nivel en Pehuajó.",
            accidenteEnPasoANivel ,
            new Ubicacion(-35.855811, -61.940589),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2020, 1, 27).atStartOfDay()
    );
    Hecho derrumbeEnRoqueSPenia = new Hecho(Long.valueOf(5),"Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
            "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio.",
            derrumbeObraEnConstruccion,
            new Ubicacion(-26.780008, -60.458782),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2016, 6, 4).atStartOfDay()
    );
    List<Hecho> listaDeHechos = new ArrayList<>();
    Fuente unaFuente = new Fuente("Dummy", TipoFuente.ESTATICA, "dummy/dummy.csv");


    Coleccion laColeccion;

    @BeforeEach
    void setUp() {
        
        this.listaDeHechos.add(caidaAvionStaFe);
        this.listaDeHechos.add(derrumbeEnRoqueSPenia);
        this.listaDeHechos.add(accPasoNivelPehuajo);
        this.listaDeHechos.add(caidaAvionOlavarria);
        this.listaDeHechos.add(accidenteMaqIndustrial);
       // this.unaFuente.setHechos(listaDeHechos);
        this.laColeccion = new Coleccion("Hechos 2000/10",
                "Aquí se encuentran los hechos de la decada 2000/10");
    }

    @Test
    public void testCriterioFecha() {

        CriterioFecha criterioFecha = new CriterioFecha(LocalDate.of(2000, 1, 1).atStartOfDay(), LocalDate.of(2010, 1, 1).atStartOfDay());

        laColeccion.setCriterioDePertenencia(criterioFecha);
        laColeccion.agregarHechos(listaDeHechos);

        Assertions.assertNotNull(laColeccion);
        Assertions.assertEquals(3, laColeccion.getHechos().size());

    }

    @Test
    public void testCriterioCompuesto() {

        CriterioFecha criterioFecha = new CriterioFecha(LocalDateTime.of(2000, 1, 1,0,0,0), LocalDateTime.of(2010, 1, 1,0,0,0));
        CriterioCategoria criterioCategoria = new CriterioCategoria(caidaAeronave);
        CriterioCompuesto criterioCompuesto = new CriterioCompuesto();
        criterioCompuesto.addCriterio(criterioFecha);
        criterioCompuesto.addCriterio(criterioCategoria);

       
        laColeccion.setCriterioDePertenencia(criterioCompuesto);
        laColeccion.agregarHechos(listaDeHechos);

        Assertions.assertNotNull(laColeccion);
        Assertions.assertEquals(2, laColeccion.getHechos().size());

    }


}
