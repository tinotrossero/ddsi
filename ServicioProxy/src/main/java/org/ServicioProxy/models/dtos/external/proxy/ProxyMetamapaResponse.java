package org.ServicioProxy.models.dtos.external.proxy;

import java.util.List;

import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import lombok.Getter;
import lombok.Setter;

public class ProxyMetamapaResponse {
    
    @Getter
    @Setter
    Integer current_page;

    @Getter
    @Setter
    List<HechoDTO> data;

    @Getter
    @Setter
    String first_page_url;

    @Getter
    @Setter
    Integer from;

    @Getter
    @Setter
    Integer last_page;

    @Getter
    @Setter
    String last_page_url;

    @Getter
    @Setter
    String next_page_url;

    @Getter
    @Setter
    String path;

    @Getter
    @Setter
    Integer per_page;

    @Getter
    @Setter
    String prev_page_url;

    @Getter
    @Setter
    Integer to;

    @Getter
    @Setter
    Integer total;
    
    

}
