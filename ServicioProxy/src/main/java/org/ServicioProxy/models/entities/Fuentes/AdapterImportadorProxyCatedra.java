package org.ServicioProxy.models.entities.Fuentes;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.reactive.function.client.WebClient;

import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;

import org.ServicioProxy.models.dtos.external.proxy.ProxyCatedraResponse;
import org.ServicioProxy.models.entities.Coleccion.Categoria;
import org.ServicioProxy.models.entities.Coleccion.Hecho;
import org.ServicioProxy.models.entities.Coleccion.TipoOrigen;
import org.ServicioProxy.models.entities.Coleccion.Ubicacion;
import lombok.Setter;

public class AdapterImportadorProxyCatedra implements ImportadorFuente {

    @Setter
    ImportadorProxyCatedra importador;

    public AdapterImportadorProxyCatedra (ImportadorProxyCatedra importadorProxy){
        setImportador(importadorProxy);
    }
    
    @Override
    public List<Hecho> importarFuente(Fuente fuente, WebClient webClient) {

        webClient = WebClient.builder()
            .baseUrl(fuente.getRuta())
            .build();

        ProxyCatedraResponse hechosInput = importador.obtenerHechos(webClient);
        List<Hecho> hechos = new ArrayList<>();
        
        for (HechoDTO hechoDTO : hechosInput.getData()) {
            Hecho hecho = new Hecho(
                hechoDTO.getId(),
                hechoDTO.getTitulo(),
                hechoDTO.getDescripcion(),
                new Categoria(hechoDTO.getCategoria()),
                new Ubicacion(hechoDTO.getLatitud(), hechoDTO.getLongitud()),
                TipoOrigen.CARGA_DATASET,
                LocalDateTime.parse(hechoDTO.getFecha_hecho(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                LocalDateTime.parse(hechoDTO.getCreated_at(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                LocalDateTime.parse(hechoDTO.getUpdated_at(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                fuente
                );
            hechos.add(hecho);
        }

        return hechos;
    }



    
}
