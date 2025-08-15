package __tpa_mi_no_grupo_07.test.Etiquetado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

public class EtiquetadoTest {

    Categoria caidaAeronave = new Categoria("");
    Etiqueta olavarria = new Etiqueta();
    Etiqueta grave = new Etiqueta();
    Hecho caidaAvionOlavarria = new Hecho("Caída de aeronave impacta en Olavarría",
            "Descripción caída de Aeronave en Olavarria.",
            caidaAeronave,
            new Ubicacion(-36.868375, -60.343297),
            TipoOrigen.CARGA_MANUAL,
            LocalDate.of(2001, 11, 29).atStartOfDay(),
            null
    );

    @Test
    public void testEtiquetado(){

        caidaAvionOlavarria.setEtiqueta(List.of(olavarria,grave));
        Assertions.assertEquals(2, caidaAvionOlavarria.getEtiqueta().size());

    }
}
