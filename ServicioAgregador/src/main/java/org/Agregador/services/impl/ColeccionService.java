package org.Agregador.services.impl;


import jakarta.transaction.Transactional;
import org.Agregador.helpers.HaversineUtil;
import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import org.Agregador.models.dtos.input.ColeccionInputDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.CategoriaDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.dtos.output.PageResponse;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.entities.CriteriosPertenencia.*;
import org.Agregador.models.repository.*;
import org.Agregador.services.IColeccionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ColeccionService implements IColeccionService {
    private final IColeccionesRepository coleccionesRepository;
    private final ICriterioDePertenenciaRepository criterioDePertenenciaRepository;
    private final ICategoriaRepository categoriaRepository;
    private final IHechoRepository hechoRepository;
    public NormalizadorStrings normalizador;
    private final IConsensoRepository consensoRepository;
    public HaversineUtil haversine;
    public IFuenteRepository fuenteRepository;

    public ColeccionService(IHechoRepository hechoRepository, IColeccionesRepository coleccionesRepository,
                            ICategoriaRepository categoriaRepository, NormalizadorStrings normalizador, IFuenteRepository fuenteRepository,
                            ICriterioDePertenenciaRepository criterioDePertenenciaRepository, IConsensoRepository consensoRepository){
        this.hechoRepository = hechoRepository;
        this.coleccionesRepository = coleccionesRepository;
        this.categoriaRepository = categoriaRepository;
        this.normalizador = normalizador;
        this.fuenteRepository = fuenteRepository;
        this.criterioDePertenenciaRepository = criterioDePertenenciaRepository;
        this.consensoRepository = consensoRepository;
    }
    @Override
    public void crearColeccion(ColeccionInputDTO coleccionInputDTO){
        List<Hecho> hechos = this.hechoRepository.buscarPorListadoDeFuentes(coleccionInputDTO.getFuentesId());
        Coleccion coleccion = this.dtoToColeccion(coleccionInputDTO);
        coleccion.agregarHechos(hechos);
        coleccionesRepository.save(coleccion);
    }

    @Override
    public ColeccionOutputDTO obtenerColeccion(Long id){
        return coleccionToDTO(coleccionesRepository.findById(id).get());
    }

    @Override
    public void eliminarColeccion(Long id){
        Coleccion coleccion = coleccionesRepository.findById(id).get();
        coleccionesRepository.delete(coleccion);
    }
    @Transactional
    @Override
    public void actualizarColeccion(ColeccionInputDTO coleccionInputDTO){
        Coleccion coleccion = coleccionesRepository.findById(coleccionInputDTO.getId()).get();
        Consenso consenso = consensoRepository.findByTipoConsenso(coleccionInputDTO.getTipoConsenso());

        //SON LAS FUENTES Q TIENE LA COLECCION
        List<Long> idsFuentesEnColeccion = coleccion.getFuentes().stream().map(Fuente::getId).toList();
        //SON LAS FUENTES Q VIENEN EN EL DTO
        List<Long> idsFuentes = coleccionInputDTO.getFuentesId();
        //AGREGO TODAS A LA COLECCION
        idsFuentes.forEach(fuenteId -> {agregarFuente(coleccion.getId(), fuenteId);});
        //ELIMINO LAS Q NO VINIERON EN EL DTO
        for(Long idFuenteEnColeccion : idsFuentesEnColeccion) {
            if(!idsFuentes.contains(idFuenteEnColeccion)){
                eliminarFuente(coleccion.getId(),idFuenteEnColeccion);
            }
        }
        if(coleccionInputDTO.getTitulo() != null){
            coleccion.setTitulo(coleccionInputDTO.getTitulo());
        }
        if(coleccionInputDTO.getDescripcion() != null){
            coleccion.setDescripcion(coleccionInputDTO.getDescripcion());
        }
        if(coleccionInputDTO.getCriterioDePertenenciaId() != null){
            //Long id = Long.parseLong(coleccionInputDTO.getCriterioDePertenenciaId());
            List<Long> criteriosId = coleccionInputDTO.getCriterioDePertenenciaId();
            if(criteriosId.size()>1) {
                CriterioCompuesto compuesto = new CriterioCompuesto();
                for (Long criterioId : criteriosId) {
                    CriterioPertenencia criterioNuevo = criterioDePertenenciaRepository.findById(criterioId).get();
                    compuesto.addCriterio(criterioNuevo);
                }
                coleccion.setCriterioDePertenencia(compuesto);
            }
            coleccion.setCriterioDePertenencia(criterioDePertenenciaRepository.findById(criteriosId.get(0)).get());
            //AL CAMBIAR EL CRITERIO DE PERTENENCIA, VACIO LA COLECCION DE HECHOS

            List<Hecho> hechos = this.hechoRepository.buscarPorListadoDeFuentes(idsFuentes);
            coleccion.vaciarHechos();
            coleccion.agregarHechos(hechos);

        }
        if(coleccionInputDTO.getTipoConsenso() != null){
            coleccion.setTipoConsenso(consenso);
        }

        coleccionesRepository.save(coleccion);
    }
    @Transactional
    @Override
    public void agregarFuente(Long idCole, Long idInterno) {
        try {
            Coleccion coleccionRepos = coleccionesRepository.findById(idCole).get();
            List<Long> idsFuentes = coleccionRepos.getFuentes().stream().map(Fuente::getId).toList();
            if(!idsFuentes.contains(idInterno)){
                coleccionRepos.agregarFuente(fuenteRepository.findyById(idInterno));
                coleccionesRepository.save(coleccionRepos);
            }
        }
        catch (Exception e){
            System.out.println("El id proporcionado no está asociado a ninguna fuente o coleccion." + e.getMessage());
        }
    }

    @Override
    public void eliminarFuente(Long idCole, Long idInterno) {
        try {
            Coleccion coleccionRepos = coleccionesRepository.findById(idCole).get();
            coleccionRepos.eliminarFuente(fuenteRepository.findyById(idInterno));
            coleccionesRepository.save(coleccionRepos);
        }
        catch(Exception e){
            System.out.println("El id proporcionado no está asociado a ninguna fuente o coleccion." + e.getMessage());
        }
    }
    @Override
    public List<CategoriaDTO> obtenerTodasLasCategorias() {
        return categoriaRepository.findAll()
                .stream()
                .map(c -> new CategoriaDTO(c.getId(), c.getTipo()))
                .toList();
    }



//    public CriterioPertenencia obtenerCriterio(String unCriterio, ColeccionInputDTO dto){
//        String criterio = normalizador.normalizar(unCriterio);
//        switch (criterio) {
//            case "FECHA" -> {
//
//                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//                LocalDateTime fin = LocalDateTime.parse(dto.getFecha_fin(), formatter);
//                LocalDateTime inicio = LocalDateTime.parse(dto.getFecha_inicio(), formatter);
//
//                return new CriterioFecha(inicio, fin);
//            }
//            case "CATEGORIA" -> {
//                return new CriterioCategoria(categoriaRepository.findByTipo(normalizador.normalizar(dto.getTipoCategoria())).get());
//            }
//            case "TITULO" -> {
//                return new CriterioTitulo(normalizador.normalizar(dto.getTitulo()));
//            }
//            case "UBICACION" -> {
//                Ubicacion ubicacion = new Ubicacion(Double.parseDouble(dto.getLatitud()), Double.parseDouble(dto.getLongitud()));
//                return new CriterioUbicacion(ubicacion, Integer.parseInt(dto.getDistanciaMaximaEnKm()));
//            }
//        }
//        return null;
//    }

    public List<CriterioPertenencia> obtenerCriteriosDePertenencia(){
        return criterioDePertenenciaRepository.findAll();
    }

    public Coleccion dtoToColeccion(ColeccionInputDTO coleccionInputDTO) {
        String titulo = coleccionInputDTO.getTitulo();
        String descrip = coleccionInputDTO.getDescripcion();
        Consenso consenso = consensoRepository.findByTipoConsenso(coleccionInputDTO.getTipoConsenso());
        CriterioPertenencia criterio;
        // List<Long> criterios = coleccionInputDTO.getCriterioDePertenenciaId().stream().map(criterio -> normalizador.normalizar(criterio)).toList();
        if(coleccionInputDTO.getCriterioDePertenenciaId().size()>1) {
            CriterioCompuesto compuesto = new CriterioCompuesto();
            for(Long criterioId : coleccionInputDTO.getCriterioDePertenenciaId()) {
                CriterioPertenencia criterioNuevo = criterioDePertenenciaRepository.findById(criterioId).get();
                compuesto.addCriterio(criterioNuevo);
            }
            Coleccion coleccion = new Coleccion(titulo, descrip, compuesto, consenso);
            coleccion.agregarFuentes(fuenteRepository.findByIdIn(coleccionInputDTO.getFuentesId()));
            //   coleccion.agregarHechos(hechoRepository.devuelveHechos(coleccionInputDTO.getHechosId()));
            return coleccion;
        }

        criterio = criterioDePertenenciaRepository.findById(coleccionInputDTO.getCriterioDePertenenciaId().get(0)).get();

        Coleccion coleccion = new Coleccion(titulo, descrip, criterio,consenso);
        // Long id = coleccionInputDTO.getFuentesId().get(0);
        coleccion.agregarFuentes(fuenteRepository.findByIdIn(coleccionInputDTO.getFuentesId()));

        return coleccion;
    }

    @Override
    public List<ColeccionOutputDTO> devuelveColeccionesDisponibles(){
        return coleccionesRepository.findAll().stream().map(this::coleccionToDTO).toList();
    }

    public ColeccionOutputDTO coleccionToDTO(Coleccion coleccion){
        if(!criterioDePertenenciaRepository.esCompuesto(coleccion.getCriterioDePertenencia().getId()).isEmpty()) {
            CriterioCompuesto compuesto = criterioDePertenenciaRepository.obtenerCriterioCompuesto(coleccion.getCriterioDePertenencia().getId());
            return new ColeccionOutputDTO(coleccion.getId(), coleccion.getTitulo(), coleccion.getHechosActivos().stream().map(Hecho::getTitulo).toList(), coleccion.getDescripcion(),
                    compuesto.getCriterios().stream().map(CriterioPertenencia::getDescripcion).toList());
        }
        else
            return new ColeccionOutputDTO(coleccion.getId(), coleccion.getTitulo(),
                    coleccion.getHechosActivos().stream().map(Hecho::getTitulo).toList(), coleccion.getDescripcion(),
                    Optional.ofNullable(coleccion.getCriterioDePertenencia().getDescripcion())
                            .map(List::of)
                            .orElseGet(List::of));
    }




    private PageResponse<HechoOutputDTO> filtrarColeccionPorParamsPaginados(
            Long idColeccion,
            boolean curada,
            QueryParamsHechoInputDTO params,
            Integer page,
            Integer size
    ) {
        // ✅ igual que HechoService
        params.setCategoria(normalizador.normalizarONull(params.getCategoria()));
        params.setProvincia(normalizador.normalizarONull(params.getProvincia()));
        params.setFuente(params.getFuente()); // no normalices URL acá; tu repo ya hace UPPER(f.nombre)

        Pageable pageable = PageRequest.of(page, size);

        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;

        if (params.getFecha_acontecimiento_desde() != null) {
            fechaDesde = LocalDateTime.parse(params.getFecha_acontecimiento_desde());
            fechaHasta = LocalDateTime.parse(params.getFecha_acontecimiento_hasta());
        }

        // OJO: en tu HechoService normalizás así antes de mandar al repo
        String categoria = normalizador.normalizarONull(params.getCategoria());
        String provincia = normalizador.normalizarONull(params.getProvincia());
        String fuente = normalizador.normalizarONull(params.getFuente());

        Page<Hecho> hechosPage;

        if (!curada) {
            hechosPage = hechoRepository.filtrarPorParametrosEnColeccion(
                    idColeccion,
                    categoria,
                    params.getFecha_reporte_desde(),
                    params.getFecha_reporte_hasta(),
                    fechaDesde,
                    fechaHasta,
                    provincia,
                    fuente,
                    pageable
            );
        } else {
            hechosPage = hechoRepository.filtrarPorParametrosEnColeccionCurada(
                    idColeccion,
                    categoria,
                    params.getFecha_reporte_desde(),
                    params.getFecha_reporte_hasta(),
                    fechaDesde,
                    fechaHasta,
                    provincia,
                    fuente,
                    pageable
            );
        }

        List<HechoOutputDTO> resultado = hechosPage.getContent().stream()
                .map(this::hechoToDTO)
                .toList();

        return new PageResponse<>(
                resultado,
                page,
                size,
                hechosPage.getTotalElements(),
                hechosPage.getTotalPages()
        );
    }

    @Override
    public PageResponse<HechoOutputDTO> filtrarHechosDeColeccionPaginados(
            Long idColeccion,
            QueryParamsHechoInputDTO params,
            Integer page,
            Integer size
    ) {
        return filtrarColeccionPorParamsPaginados(idColeccion, false, params, page, size);
    }

    @Override
    public PageResponse<HechoOutputDTO> navegacionCuradaPaginada(
            Long idColeccion,
            QueryParamsHechoInputDTO params,
            Integer page,
            Integer size
    ) {
        Coleccion coleccion = coleccionesRepository.findById(idColeccion).get();
        if(coleccion.getTipoConsenso() == null)
        {
            return filtrarColeccionPorParamsPaginados(idColeccion, false, params, page, size);
        }
        else {
            return filtrarColeccionPorParamsPaginados(idColeccion, true, params, page, size);
        }
    }





    @Override
    public ColeccionOutputDTO obtenerColeccionConMasHechos() {
        Coleccion c = coleccionesRepository.findTop1ByOrderByHechosDesc();
        return c == null ? null : coleccionToDTO(c);
    }



    static List<Hecho> getHechos(QueryParamsHechoInputDTO paramsHechoInputDTO, List<Hecho> hechos, NormalizadorStrings normalizador) {
        if(paramsHechoInputDTO.getCategoria() != null){
            //NORMALIZO LA CATEGORIA DE FILTRO
            String categoriaFiltro = normalizador.normalizar(paramsHechoInputDTO.getCategoria());
            //FILTRO
            hechos = hechos.stream().filter(hecho ->  normalizador.normalizar(hecho.getCategoria().getTipo()).equals(categoriaFiltro)).toList();
        }
        if (paramsHechoInputDTO.getFecha_reporte_desde() != null) {
            //CONVERTIR STRING A FECHA
            LocalDateTime fechaReporteDesde = LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_desde());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDeCarga().isAfter(fechaReporteDesde)).toList();
        }
        if (paramsHechoInputDTO.getFecha_reporte_hasta() != null){
            LocalDateTime fechaReporteHasta = LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_hasta());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDeCarga().isBefore(fechaReporteHasta)).toList();
        }
        if (paramsHechoInputDTO.getFecha_acontecimiento_desde()!= null){
            LocalDateTime fechaAcontecimientoDesde = LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_desde());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isAfter(fechaAcontecimientoDesde)).toList();
        }
        if (paramsHechoInputDTO.getFecha_acontecimiento_hasta()!= null){
            LocalDateTime fechaAcontecimientoHasta = LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_hasta());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isBefore(fechaAcontecimientoHasta)).toList();
        }
        return hechos;
    }

    public HechoOutputDTO hechoToDTO(Hecho hecho) {
        HechoOutputDTO dto = new HechoOutputDTO();
        Optional.ofNullable(hecho.getId())
                .ifPresent(dto::setIdInterno);

        Optional.ofNullable(hecho.getTitulo())
                .ifPresent(dto::setTitulo);

        Optional.ofNullable(hecho.getDescripcion())
                .ifPresent(dto::setDescripcion);

        Optional.ofNullable(hecho.getCategoria())
                .map(Categoria::getTipo)
                .ifPresent(dto::setCategoria);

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
    public Boolean cambiarConsenso(String idColeccion, String nuevoConsenso) {
        try {
            Consenso consenso = consensoRepository.findByTipoConsenso(nuevoConsenso);
            Coleccion coleccion = coleccionesRepository.findById(Long.valueOf(idColeccion)).orElse(null);
            if (coleccion == null) {
                return false; // No existe la colección con ese ID
            }
            coleccion.setTipoConsenso(consenso);
            coleccionesRepository.save(coleccion);
            return true; // éxito
        } catch (IllegalArgumentException e) {
            // El string no coincide con ningún valor del enum
            return false;
        }
    }






}