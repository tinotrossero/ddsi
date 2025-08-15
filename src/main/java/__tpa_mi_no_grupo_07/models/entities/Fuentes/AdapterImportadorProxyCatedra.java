package __tpa_mi_no_grupo_07.models.entities.Fuentes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Categoria;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.TipoFuente;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.TipoOrigen;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Ubicacion;
import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.external.proxy.ProxyResponse;
import lombok.Setter;

public class AdapterImportadorProxyCatedra implements ImportadorFuente {

    @Setter
    ImportadorProxyCatedra importador;

    public AdapterImportadorProxyCatedra (ImportadorProxyCatedra importadorProxy){
        setImportador(importadorProxy);
    }
    
    @Override
    public List<Hecho> importarFuente(Fuente fuente) {
        ProxyResponse hechosInput = importador.obtenerHechos();
        List<Hecho> hechos = new ArrayList<>();
        
        for (HechoDTO hechoDTO : hechosInput.getData()) {
            Hecho hecho = new Hecho(
                hechoDTO.getId(),
                hechoDTO.getTitulo(),
                hechoDTO.getDescripcion(),
                new Categoria(hechoDTO.getCategoria()),
                new Ubicacion(hechoDTO.getLatitud(),hechoDTO.getLongitud()),
                TipoOrigen.CARGA_CONTRIBUYENTE,
                LocalDateTime.parse(hechoDTO.getFecha_hecho(), DateTimeFormatter.ISO_DATE_TIME),
                LocalDateTime.parse(hechoDTO.getCreated_at(), DateTimeFormatter.ISO_DATE_TIME),
                fuente
                );
            hechos.add(hecho);
        }

        return hechos;
    }


    
}
