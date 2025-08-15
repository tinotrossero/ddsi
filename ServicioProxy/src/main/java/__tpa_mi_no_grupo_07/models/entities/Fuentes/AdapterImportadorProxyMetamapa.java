package __tpa_mi_no_grupo_07.models.entities.Fuentes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.reactive.function.client.WebClient;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;

import __tpa_mi_no_grupo_07.models.dtos.external.proxy.ProxyMetamapaResponse;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Categoria;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.TipoOrigen;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Ubicacion;
import lombok.Setter;

public class AdapterImportadorProxyMetamapa implements ImportadorFuente {

    @Setter
    ImportadorProxyMetamapa importador;

    public AdapterImportadorProxyMetamapa (ImportadorProxyMetamapa importadorProxy){
        setImportador(importadorProxy);
    }
    

    @Override
    public List<Hecho> importarFuente(Fuente fuente, WebClient webClient) {
        webClient = WebClient.builder()
            .baseUrl(fuente.getRuta())
            .build();
        ProxyMetamapaResponse hechosInput = importador.obtenerHechos(webClient);
        List<Hecho> hechos = new ArrayList<>();

        for (HechoDTO hechoDTO : hechosInput.getData()) {
            Hecho hecho = new Hecho(
                hechoDTO.getId(),
                hechoDTO.getTitulo(),
                hechoDTO.getDescripcion(),
                new Categoria(hechoDTO.getCategoria()),
                new Ubicacion(hechoDTO.getLatitud(), hechoDTO.getLongitud()),
                TipoOrigen.CARGA_DATASET,
                LocalDateTime.parse(hechoDTO.getFecha_hecho(), DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm:ss")),
                LocalDateTime.parse(hechoDTO.getCreated_at(), DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm:ss")),
                LocalDateTime.parse(hechoDTO.getUpdated_at(), DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm:ss")),
                fuente
            );
            hechos.add(hecho);
        }

        return hechos;
    }


    
}
