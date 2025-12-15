package org.Agregador.models.entities.Coleccion;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class GrupoHechos {
    List<Hecho> hechos = new ArrayList<>();
    LocalDate fechaDia;
    Categoria categoria;
    Ubicacion ubicacionMedia;
    int cantFuentesDistintas;
}
