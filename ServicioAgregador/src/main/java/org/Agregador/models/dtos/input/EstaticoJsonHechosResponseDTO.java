package org.Agregador.models.dtos.input;

import lombok.Data;
import org.Agregador.models.dtos.input.HechoInputDTO;

import java.util.List;

@Data
public class EstaticoJsonHechosResponseDTO {
    private List<HechoInputDTO> hechos;

    public EstaticoJsonHechosResponseDTO(List<HechoInputDTO> hechos) {
        this.hechos = hechos;
    }
}
