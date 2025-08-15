package org.ServicioDinamico.services.impl;

import org.ServicioDinamico.models.dtos.input.ContenidoMultimediaDTO;
import org.ServicioDinamico.models.dtos.input.HechoInputDTO;
import org.ServicioDinamico.models.entities.Hechos.*;
import org.ServicioDinamico.models.repository.ICategoriaRepository;
import org.ServicioDinamico.models.repository.IHechoRepository;
import org.ServicioDinamico.services.IHechoService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechosRepository;
    @Autowired
    private ICategoriaRepository categoriaRepository;

    public void subirHecho(HechoInputDTO hechoInputDTO) {
        String titulo = hechoInputDTO.getTitulo();
        String descrp = hechoInputDTO.getDescripcion();
        Ubicacion ubicacion = new Ubicacion(hechoInputDTO.getLatitud(), hechoInputDTO.getLongitud());
        LocalDateTime fecha_del_hecho = LocalDateTime.parse(hechoInputDTO.getFechaDelHecho());
        Categoria categoria = categoriaRepository.buscar_por_ID(hechoInputDTO.getCategoriaId());




        List<ContenidoMultimedia> contenidosMultimedia = hechoInputDTO.getContenidosMultimedia()
                .stream()
                .map(this::mapperContenidoMultimedia)
                .toList();

        Hecho hecho = new Hecho(titulo, descrp, categoria,contenidosMultimedia , ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE, fecha_del_hecho);
        hechosRepository.guardar(hecho);
    }


    public void editarHecho(HechoInputDTO hechoInputDTO) {

        int limite_dias_para_editar = 7;
        var hecho = hechosRepository.buscarID(hechoInputDTO.getId());

        if (hecho.getFechaDeCarga().plusDays(limite_dias_para_editar).isAfter(LocalDateTime.now())) {

            hecho.setTitulo(hechoInputDTO.getTitulo());
            hecho.setDescripcion(hechoInputDTO.getDescripcion());
            Categoria categoria = categoriaRepository.buscar_por_ID(hechoInputDTO.getCategoriaId());
            hecho.setCategoria(categoria);
            Ubicacion ubicacion = new Ubicacion(hechoInputDTO.getLatitud(), hechoInputDTO.getLongitud());
            hecho.setUbicacion(ubicacion);

            List<ContenidoMultimedia> contenidosMultimedia = hechoInputDTO.getContenidosMultimedia()
                    .stream()
                    .map(this::mapperContenidoMultimedia)
                    .toList();

            hecho.setContenidosMultimedia(contenidosMultimedia);


        }
    }

        private ContenidoMultimedia mapperContenidoMultimedia (ContenidoMultimediaDTO dto){
            ContenidoMultimedia contenidoMultimedia= new ContenidoMultimedia();

            contenidoMultimedia.setRuta(dto.getRuta());
            TipoMultimedia tipo = TipoMultimedia.valueOf(dto.getTipo().toUpperCase());
            contenidoMultimedia.setTipo(tipo);

            return contenidoMultimedia;
        }


}