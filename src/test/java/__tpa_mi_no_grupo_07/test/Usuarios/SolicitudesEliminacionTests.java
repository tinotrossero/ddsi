package __tpa_mi_no_grupo_07.test.Usuarios;

import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import __tpa_mi_no_grupo_07.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import __tpa_mi_no_grupo_07.models.entities.SolicitudDeEliminacion.TipoEstado;
import __tpa_mi_no_grupo_07.models.entities.Usuario.Administrador;
import __tpa_mi_no_grupo_07.models.entities.Usuario.Contribuyente;
import __tpa_mi_no_grupo_07.models.entities.Usuario.Usuario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;


public class SolicitudesEliminacionTests {
    Contribuyente contribuyente = new Contribuyente("Al Simmons");
    Categoria eventoSanitario = new Categoria("");

    Usuario usuarioAdmin = new Usuario();

    Administrador admin = new Administrador("Mark Scott", usuarioAdmin);
    Ubicacion ubicacionHecho = new Ubicacion(-32.786098, -60.741543);
    Hecho hecho = new Hecho("Brote de enfermedad contagiosa causa estragos en San Lorenzo, Santa Fe",
            "Grave brote de enfermedad contagiosa ocurrió en las inmediaciones de San Lorenzo, Santa Fe. El incidente dejó varios heridos y daños materiales. Se ha declarado estado de emergencia en la región para facilitar la asistencia.",
            eventoSanitario,
            ubicacionHecho,
            TipoOrigen.CARGA_DATASET,
            LocalDate.of(2005,7,5).atStartOfDay(),null);

    @Test
    public void testSolicitudDeEliminacionConDescripcionCorta() {

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new SolicitudDeEliminacion(hecho.getId(), "Este hecho no es reelevante para el sistema", "Al Simmons");
        });

        Assertions.assertEquals("La descripción debe tener al menos 500 caracteres.", exception.getMessage());

    }
//    @Test
//    public void testRealizarSolicitudDeEliminacion() {
//        SolicitudDeEliminacion solicitud = contribuyente.solicitarEliminacion(hecho,"Everything that you thought had meaning: every hope, dream, or moment of happiness. None of it matters as you lie bleeding out on the battlefield. None of it changes what a speeding rock does to a body, we all die. But does that mean our lives are meaningless? Does that mean that there was no point in our being born? Would you say that of our slain comrades? What about their lives? Were they meaningless?... They were not! Their memory serves as an example to us all! The courageous fallen! The anguished fallen! Their lives have meaning because we the living refuse to forget them! And as we ride to certain death, we trust our successors to do the same for us! Because my soldiers do not buckle or yield when faced with the cruelty of this world! My soldiers push forward! My soldiers scream out! My soldiers RAAAAAGE!");
//        Assertions.assertTrue(solicitud.getPendiente());
//
//    }
    @Test
    public void testRechazarSolicitudDeEliminacion() {

        SolicitudDeEliminacion solicitud = new SolicitudDeEliminacion(hecho.getId(),"Everything that you thought had meaning: every hope, dream, or moment of happiness. None of it matters as you lie bleeding out on the battlefield. None of it changes what a speeding rock does to a body, we all die. But does that mean our lives are meaningless? Does that mean that there was no point in our being born? Would you say that of our slain comrades? What about their lives? Were they meaningless?... They were not! Their memory serves as an example to us all! The courageous fallen! The anguished fallen! Their lives have meaning because we the living refuse to forget them! And as we ride to certain death, we trust our successors to do the same for us! Because my soldiers do not buckle or yield when faced with the cruelty of this world! " +
                "My soldiers push forward! My soldiers scream out! My soldiers RAAAAAGE!", "Al Simmons");
        solicitud.setEstado(TipoEstado.RECHAZADO);
        Assertions.assertFalse(hecho.getEliminado());

        //Demostramos que como la solicitud fue rechazada, el hecho se peude agregar a cualquier coleccion
        Fuente fuenteDummy = new Fuente("Dummy",TipoFuente.ESTATICA,"Jijoooooo");
        Coleccion coleccionDummy = new Coleccion("Coleccion Dummy","Dummy dumb");
        coleccionDummy.agregarHecho(hecho);
        Assertions.assertEquals(1,coleccionDummy.getHechos().size());
        //Assertions.assertNull(solicitud);  //TODO ver como hacemos para "eliminar" la solicitud
    }

    @Test
    public void testAceptarSolicitudDeEliminacion() {

        SolicitudDeEliminacion solicitud = new SolicitudDeEliminacion(hecho.getId(),"Everything that you thought had meaning: every hope, dream, or moment of happiness. None of it matters as you lie bleeding out on the battlefield. None of it changes what a speeding rock does to a body, we all die. But does that mean our lives are meaningless? Does that mean that there was no point in our being born? Would you say that of our slain comrades? What about their lives? Were they meaningless?... They were not! Their memory serves as an example to us all! The courageous fallen! The anguished fallen! Their lives have meaning because we the living refuse to forget them! And as we ride to certain death, we trust our successors to do the same for us! Because my soldiers do not buckle or yield when faced with the cruelty of this world! " +
                "My soldiers push forward! My soldiers scream out! My soldiers RAAAAAGE!","Al Simmons");

        //SIMULAMOS ELIMINACION
        solicitud.setEstado(TipoEstado.ACEPTADO);
        hecho.setEliminado(true);

        Assertions.assertEquals(TipoEstado.ACEPTADO, solicitud.getEstadoActual());
        Assertions.assertTrue(hecho.getEliminado());

        //Demostramos que como la solicitud fue aceptada, el hecho no se puede agregar a cualquier coleccion
        Fuente fuenteDummy = new Fuente("Dummy",TipoFuente.ESTATICA,"Jijoooooo");
        Coleccion coleccionDummy = new Coleccion("Coleccion Dummy","Dummy dumb");
        coleccionDummy.agregarHecho(hecho);
        Assertions.assertEquals(0,coleccionDummy.getHechos().size());
    }

}
