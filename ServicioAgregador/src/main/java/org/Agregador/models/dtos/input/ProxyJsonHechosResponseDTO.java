package org.Agregador.models.dtos.input;

import lombok.Data;
import java.util.List;

@Data
public class ProxyJsonHechosResponseDTO {
    private List<ProxyInputDTO> data;

    public ProxyJsonHechosResponseDTO(List<ProxyInputDTO> hechos) {
        this.data = hechos;
    }
}
