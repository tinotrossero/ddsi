package org.Agregador.services.impl;


import org.Agregador.helpers.HaversineUtil;
import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.ColeccionInputDTO;
import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.dtos.output.ColeccionOutputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.Coleccion;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.TipoConsenso;
import org.Agregador.models.entities.Coleccion.Ubicacion;
import org.Agregador.models.entities.CriteriosPertenencia.*;
import org.Agregador.models.repository.*;
import org.Agregador.models.repository.impl.FuenteRepository;
import org.Agregador.services.IColeccionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Service
public class ColeccionService implements IColeccionService {
    private final IColeccionesRepository coleccionesRepository;
    private final ICriterioDePertenenciaRepository criterioDePertenenciaRepository;
    private final ICategoriaRepository categoriaRepository;
    private final IHechoRepository hechoRepository;
    public NormalizadorStrings normalizador;
    public HaversineUtil haversine;
    public IFuenteRepository fuenteRepository;

    public ColeccionService(IHechoRepository hechoRepository, IColeccionesRepository coleccionesRepository,
                            ICategoriaRepository categoriaRepository, NormalizadorStrings normalizador, IFuenteRepository fuenteRepository, ICriterioDePertenenciaRepository criterioDePertenenciaRepository){
        this.hechoRepository = hechoRepository;
        this.coleccionesRepository = coleccionesRepository;
        this.categoriaRepository = categoriaRepository;
        this.normalizador = normalizador;
        this.fuenteRepository = fuenteRepository;
        this.criterioDePertenenciaRepository = criterioDePertenenciaRepository;
    }
    @Override
    public void crearColeccion(ColeccionInputDTO coleccionInputDTO){
        List<Hecho> hechos = this.hechoRepository.buscarATodos();
        Coleccion coleccion = this.dtoToColeccion(coleccionInputDTO);
        coleccion.agregarHechos(hechos);
        coleccionesRepository.guardar(coleccion);
    }

    @Override
    public void eliminarColeccion(Long id){
        Coleccion coleccion = coleccionesRepository.buscarID(id);
        coleccionesRepository.borrar(coleccion);
    }

    @Override
    public void actualizarColeccion(ColeccionInputDTO coleccionInputDTO){
        Coleccion coleccion = coleccionesRepository.buscarID(coleccionInputDTO.getId());
        if(coleccionInputDTO.getTitulo() != null){
            coleccion.setTitulo(coleccionInputDTO.getTitulo());
        }
        if(coleccionInputDTO.getDescripcion() != null){
            coleccion.setDescripcion(coleccionInputDTO.getDescripcion());
        }
        if(coleccionInputDTO.getCriterioDePertenenciaId() != null){
            //Long id = Long.parseLong(coleccionInputDTO.getCriterioDePertenenciaId());
            List<String> criterios = coleccionInputDTO.getCriterioDePertenenciaId();
            if(criterios.size()>1) {
                CriterioCompuesto compuesto = new CriterioCompuesto();
                for (String criterio : criterios) {
                    CriterioDePertenencia criterioNuevo = obtenerCriterio(criterio, coleccionInputDTO);
                    compuesto.addCriterio(criterioNuevo);
                }
                coleccion.setCriterioDePertenencia(compuesto);
            }
            coleccion.setCriterioDePertenencia(obtenerCriterio(criterios.stream().findFirst().stream().toString(), coleccionInputDTO));
        }

        coleccionesRepository.actualizarColeccion(coleccion);
    }

    @Override
    public void agregarFuente(Long idCole, String ruta) {
        try {
            Coleccion coleccionRepos = coleccionesRepository.buscarID(idCole);
            coleccionRepos.agregarFuente(fuenteRepository.obtenerFuentePorRuta(ruta));
            coleccionesRepository.actualizarColeccion(coleccionRepos);
        }
        catch (Exception e){
            System.out.println("El id proporcionado no está asociado a ninguna fuente o coleccion." + e.getMessage());
        }
    }

    @Override
    public void eliminarFuente(Long idCole, String ruta) {
        try {
            Coleccion coleccionRepos = coleccionesRepository.buscarID(idCole);
            coleccionRepos.eliminarFuente(fuenteRepository.obtenerFuentePorRuta(ruta));
            coleccionesRepository.actualizarColeccion(coleccionRepos);
        }
        catch(Exception e){
            System.out.println("El id proporcionado no está asociado a ninguna fuente o coleccion." + e.getMessage());
        }
    }

    @Override
    public List<HechoOutputDTO> navegacionCurada(Long id, QueryParamsHechoInputDTO paramsHechoInputDTO) {
        List<HechoOutputDTO> hechosFiltradosXparams = filtrarHechosDeColeccion(id, paramsHechoInputDTO);
        List<Long> iDs = hechosFiltradosXparams.stream().map(hecho -> Long.parseLong(hecho.getId())).toList();
        List<Hecho> hechos = hechoRepository.devuelveHechos(iDs);
        Coleccion coleccion = coleccionesRepository.buscarID(id);
        List<Hecho> hechosFiltradosXConsenso = coleccion.filtarPorConsenso(hechos);

        return hechosFiltradosXConsenso.stream().map(this::hechoToDTO).toList();
    }

    public CriterioDePertenencia obtenerCriterio(String unCriterio, ColeccionInputDTO dto){
        String criterio = normalizador.normalizar(unCriterio);
        switch (criterio) {
            case "FECHA" -> {

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime fin = LocalDateTime.parse(dto.getFecha_fin(), formatter);
                LocalDateTime inicio = LocalDateTime.parse(dto.getFecha_inicio(), formatter);
//
//                LocalDateTime fin = LocalDateTime.parse(dto.getFecha_fin());
//                LocalDateTime inicio = LocalDateTime.parse(dto.getFecha_inicio());
                return new CriterioFecha(inicio, fin);
            }
            case "CATEGORIA" -> {
                return new CriterioCategoria(categoriaRepository.buscarTipo(normalizador.normalizar(dto.getTipoCategoria())));
            }
            case "TITULO" -> {
                return new CriterioTitulo(normalizador.normalizar(dto.getTitulo()));
            }
            case "UBICACION" -> {
                Ubicacion ubicacion = new Ubicacion(Double.parseDouble(dto.getLatitud()), Double.parseDouble(dto.getLongitud()));
                return new CriterioUbicacion(ubicacion, Integer.parseInt(dto.getDistanciaMaximaEnKm()));
            }
        }
        return null;
    }

    public Coleccion dtoToColeccion(ColeccionInputDTO coleccionInputDTO) {
        String titulo = coleccionInputDTO.getTitulo();
        String descrip = coleccionInputDTO.getDescripcion();
        List<String> criterios = coleccionInputDTO.getCriterioDePertenenciaId().stream().map(criterio -> normalizador.normalizar(criterio)).toList();
        if(criterios.size()>1) {
            CriterioCompuesto compuesto = new CriterioCompuesto();
            for(String criterio: criterios){
                CriterioDePertenencia criterioNuevo = obtenerCriterio(criterio, coleccionInputDTO);
                compuesto.addCriterio(criterioNuevo);
            }
            Coleccion coleccion = new Coleccion(titulo, descrip, compuesto);
            coleccion.agregarFuentes(fuenteRepository.obtenerFuentes(coleccionInputDTO.getFuentesId()));
         //   coleccion.agregarHechos(hechoRepository.devuelveHechos(coleccionInputDTO.getHechosId()));
            return coleccion;
        }
        String tipoDeCriterio = coleccionInputDTO.getCriterioDePertenenciaId().get(0);
        CriterioDePertenencia criterio = obtenerCriterio(tipoDeCriterio, coleccionInputDTO);

        Coleccion coleccion = new Coleccion(titulo, descrip, criterio);
        Long id = coleccionInputDTO.getFuentesId().get(0);
        coleccion.agregarFuentes(fuenteRepository.obtenerFuentes(coleccionInputDTO.getFuentesId()));

        return coleccion;
    }

    @Override
    public List<ColeccionOutputDTO> devuelveColeccionesDisponibles(){
        return coleccionesRepository.buscarATodos().stream().map(this::coleccionToDTO).toList();
    }

    public ColeccionOutputDTO coleccionToDTO(Coleccion coleccion){
        return new ColeccionOutputDTO(coleccion.getId().toString(),coleccion.getHechos().stream().map(Hecho::getTitulo).toList(), coleccion.getTitulo(), coleccion.getDescripcion(), String.valueOf(coleccion.getCriterioDePertenencia().getId()));
    }

    @Override
    public List<HechoOutputDTO> filtrarHechosDeColeccion(Long idColeccion, QueryParamsHechoInputDTO paramsHechoInputDTO){
        Coleccion coleccion = coleccionesRepository.buscarID(idColeccion);
        List<Hecho> hechosDeColeccion = coleccion.getHechos();

        List<Hecho> hechos = getHechos(paramsHechoInputDTO, hechosDeColeccion, this.normalizador);
        if (paramsHechoInputDTO.getLon() != null && paramsHechoInputDTO.getLat() != null) {
            double lat = Double.parseDouble(paramsHechoInputDTO.getLat());
            double lon = Double.parseDouble(paramsHechoInputDTO.getLon());
            hechos = hechos.stream().filter(hecho -> this.haversine.estaDentroDelRadio
                    (lat, lon, hecho.getUbicacion().getLatitud(), hecho.getUbicacion().getLongitud(),10)).toList();
        }
        return hechos.stream().map(this::hechoToDTO).toList();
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

    public HechoOutputDTO hechoToDTO(Hecho hecho){
        return new HechoOutputDTO(
                hecho.getId().toString(), hecho.getTitulo(), hecho.getDescripcion(), hecho.getCategoria().getTipo(),
                String.valueOf(hecho.getUbicacion().getLatitud()), String.valueOf(hecho.getUbicacion().getLongitud()),
                hecho.getFechaDelHecho().format(DateTimeFormatter.ISO_DATE_TIME), hecho.getFechaDeCarga().format(DateTimeFormatter.ISO_DATE_TIME));

    }
    public Boolean cambiarConsenso(String idColeccion, String nuevoConsenso) {
        try {
            TipoConsenso consenso = TipoConsenso.valueOf(nuevoConsenso.toUpperCase());
            Coleccion coleccion = coleccionesRepository.buscarID(Long.valueOf(idColeccion));
            if (coleccion == null) {
                return false; // No existe la colección con ese ID
            }
            coleccion.setTipoConsenso(consenso);
            coleccionesRepository.actualizarColeccion(coleccion);
            return true; // éxito
        } catch (IllegalArgumentException e) {
            // El string no coincide con ningún valor del enum
            return false;
        }
    }






}
