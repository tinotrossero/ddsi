package __tpa_mi_no_grupo_07.test;

import org.ServicioDinamico.models.dtos.input.ContenidoMultimediaDTO;
import org.ServicioDinamico.models.dtos.input.EdicionHechoInputDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestDataHelper {
    
    public static EdicionHechoInputDTO crearHechoInputDTODePrueba() {
        EdicionHechoInputDTO hechoDTO = new EdicionHechoInputDTO();
        hechoDTO.setTitulo("Hecho de Prueba");
        hechoDTO.setDescripcion("Este es un hecho creado para testing");
        hechoDTO.setCategoriaId(1L);
        hechoDTO.setLatitud(-34.603722);
        hechoDTO.setLongitud(-58.381592);
        hechoDTO.setFechaDelHecho(LocalDateTime.now());
        
        List<ContenidoMultimediaDTO> contenidos = new ArrayList<>();
        ContenidoMultimediaDTO contenido = new ContenidoMultimediaDTO();
        contenido.setRuta("/test/imagen.jpg");
        contenido.setTipo("IMAGEN");
        contenidos.add(contenido);
        
        hechoDTO.setContenidosMultimedia(contenidos);
        
        List<String> etiquetas = new ArrayList<>();
        etiquetas.add("test");
        etiquetas.add("prueba");
        hechoDTO.setEtiquetas(etiquetas);
        
        return hechoDTO;
    }
    
    public static List<EdicionHechoInputDTO> crearListaHechosInputDTODePrueba() {
        List<EdicionHechoInputDTO> hechos = new ArrayList<>();
        
        for (int i = 1; i <= 3; i++) {
            EdicionHechoInputDTO hecho = new EdicionHechoInputDTO();
            hecho.setTitulo("Hecho de Prueba " + i);
            hecho.setDescripcion("Descripción del hecho " + i);
            hecho.setCategoriaId(1L);
            hecho.setLatitud(-34.603722 + i * 0.01);
            hecho.setLongitud(-58.381592 + i * 0.01);
            hecho.setFechaDelHecho(LocalDateTime.now().minusDays(i));
            
            List<ContenidoMultimediaDTO> contenidos = new ArrayList<>();
            ContenidoMultimediaDTO contenido = new ContenidoMultimediaDTO();
            contenido.setRuta("/test/imagen" + i + ".jpg");
            contenido.setTipo("IMAGEN");
            contenidos.add(contenido);
            
            hecho.setContenidosMultimedia(contenidos);
            hechos.add(hecho);
        }
        
        return hechos;
    }
}