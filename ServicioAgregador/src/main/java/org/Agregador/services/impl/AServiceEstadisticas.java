package org.Agregador.services.impl;


import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.repository.IColeccionesRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.services.IAServiceEstadisticas;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;


@Service
public class AServiceEstadisticas implements IAServiceEstadisticas {

    private final IColeccionesRepository coleccionesRepository;
    private final IHechoRepository hechoRepository;

    public AServiceEstadisticas(IColeccionesRepository coleccionesRepository, IHechoRepository hechoRepository){
        this.coleccionesRepository = coleccionesRepository;
        this.hechoRepository = hechoRepository;
    }



    public List<HechoOutputDTO> obtenerTodosLosHechos() {
        List<Hecho> hechos = hechoRepository.findAll();
        return hechos.stream()
                .map(this::hechoToDTO)
                .toList();
    }



    public HechoOutputDTO hechoToDTO(Hecho hecho) {
        HechoOutputDTO dto = new HechoOutputDTO();

        Optional.ofNullable(hecho.getId())
                .ifPresent(dto::setIdInterno);

        Optional.ofNullable(hecho.getTitulo())
                .ifPresent(dto::setTitulo);

        Optional.ofNullable(hecho.getDescripcion())
                .ifPresent(dto::setDescripcion);

        // Usar métodos que llaman a repository
        dto.setCategoria(obtenerCategoria(hecho));
        dto.setProvincia(obtenerProvincia(hecho));
        dto.setColeccion(obtenerColeccion(hecho));

        Optional.ofNullable(hecho.getUbicacion())
                .map(Ubicacion::getLatitud)
                .ifPresent(dto::setLatitud);

        Optional.ofNullable(hecho.getUbicacion())
                .map(Ubicacion::getLongitud)
                .ifPresent(dto::setLongitud);

        Optional.ofNullable(hecho.getFechaDelHecho())
                .map(f -> f.format(DateTimeFormatter.ISO_DATE_TIME))
                .ifPresent(dto::setFechaDelHecho);

        Optional.ofNullable(hecho.getFechaDeCarga())
                .map(f -> f.format(DateTimeFormatter.ISO_DATE_TIME))
                .ifPresent(dto::setFechaDeCarga);

        Optional.ofNullable(hecho.getFechaActualizacion())
                .map(f -> f.format(DateTimeFormatter.ISO_DATE_TIME))
                .ifPresent(dto::setFechaDeActualizacion);

        Optional.ofNullable(hecho.getContenidosMultimedia())
                .map(list -> list.stream()
                        .map(this::mappearCMDTO)
                        .toList())
                .ifPresent(dto::setCmDTO);

        return dto;
    }

    private ContenidoMultimediaDTO mappearCMDTO (ContenidoMultimedia contenidoMultimedia){
        ContenidoMultimediaDTO cmDTO = new ContenidoMultimediaDTO();

        cmDTO.setRuta(contenidoMultimedia.getRuta());
        cmDTO.setTipo(contenidoMultimedia.getTipo().toString());

        return cmDTO;
    }

    // Métodos para obtener datos específicos de cada hecho
    private String obtenerCategoria(Hecho hecho) {
        return Optional.ofNullable(hecho.getCategoria())
                .map(Categoria::getTipo)
                .orElse(null);
    }

    private String obtenerProvincia(Hecho hecho) {
        return Optional.ofNullable(hecho.getUbicacion())
                .map(Ubicacion::getProvincia)
                .orElse(null);
    }

    private String obtenerColeccion(Hecho hecho) {
        List<Coleccion> colecciones = coleccionesRepository.findAll();
        return colecciones.stream()
                .filter(col -> col.getHechosActivos().stream().anyMatch(h -> h.getId().equals(hecho.getId())))
                .map(Coleccion::getTitulo)
                .findFirst()
                .orElse(null);
    }

}
