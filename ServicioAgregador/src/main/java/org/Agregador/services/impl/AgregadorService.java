package org.Agregador.services.impl;

import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import org.Agregador.models.dtos.input.HechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.repository.ICategoriaRepository;
import org.Agregador.models.repository.IColeccionesRepository;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.services.IAServiceDinamica;
import org.Agregador.services.IAServiceEstatica;
import org.Agregador.services.IAgregadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.Agregador.helpers.NormalizadorStrings;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Service
public class AgregadorService implements IAgregadorService {

  //@Autowired
  private final IHechoRepository hechoRepository;
  //@Autowired
  private final IColeccionesRepository coleccionesRepository;
  //@Autowired
  public ICategoriaRepository categoriaRepository;

  public IAServiceDinamica serviceDinamica;

  public IAServiceEstatica serviceEstatica;
  //@Autowired
  public NormalizadorStrings normalizador;
  public IFuenteRepository fuenteRepository;


  // Dependencias inmutables; Mejor testeabilidad; Trata el warning 'field injection not recommended'
  public AgregadorService(IHechoRepository hechoRepository, IColeccionesRepository coleccionesRepository,
                          ICategoriaRepository categoriaRepository, NormalizadorStrings normalizador){
    this.hechoRepository = hechoRepository;
    this.coleccionesRepository = coleccionesRepository;
    this.categoriaRepository = categoriaRepository;
    this.normalizador = normalizador;
  }


  public Hecho InputDTOToHecho(HechoInputDTO hechoInputDto, TipoOrigen tipoOrigen){
    // Normalizamos título, descripción y categoria
    Fuente fuente;
    Categoria categoria;
    String titulo = normalizador.normalizar(hechoInputDto.getTitulo());
    String descr = normalizador.normalizar(hechoInputDto.getDescripcion());
    String tipoCategoria = normalizador.normalizar(hechoInputDto.getCategoria());
    if(!categoriaRepository.existe(tipoCategoria)) {
      categoria = new Categoria(tipoCategoria);
      categoriaRepository.guardar(categoria);
    }
    Ubicacion ubicacion = new Ubicacion(hechoInputDto.getLatitud(), hechoInputDto.getLongitud());
    LocalDateTime fechaDelHecho = hechoInputDto.getFechaDelHecho();
    LocalDateTime fechaDeCarga = hechoInputDto.getFechaDeCarga();
    //Long id = Long.parseLong(hechoInputDto.getFuenteId());

    if(!fuenteRepository.existeFuente(Long.parseLong(hechoInputDto.getFuenteId()))){
      fuente = new Fuente(TipoFuente.ESTATICA, hechoInputDto.getFuenteId());
      fuenteRepository.guardar(fuente);
    }
    else {
      fuente = fuenteRepository.obtenerFuentePorId(Long.parseLong(hechoInputDto.getFuenteId()));
      if(fuente.getTipoFuente() == TipoFuente.DINAMICA){
        List<ContenidoMultimedia> cmDTO = hechoInputDto.getContenidoMultimedia()
                .stream()
                .map(this::mapperContenidoMultimedia)
                .toList();
        return new Hecho(titulo, descr, categoriaRepository.buscarTipo(tipoCategoria), ubicacion, tipoOrigen, fechaDelHecho, fuente,cmDTO);
      }
    }
    return new Hecho(Long.parseLong(hechoInputDto.getIdExterno()),titulo, descr, categoriaRepository.buscarTipo(tipoCategoria), ubicacion, tipoOrigen, fechaDelHecho, fechaDeCarga, fuente);

  }

  public Mono<List<Hecho>> ListaInputsToHechos(Mono<List<HechoInputDTO>> inputHechos, TipoOrigen tipoOrigen) {
    return inputHechos
            .flatMapMany(Flux::fromIterable)
            .map(input -> InputDTOToHecho(input, tipoOrigen))
            .collectList();
  }


  public Mono<List<Hecho>> GuardarHechos(List<Hecho> hechos) {
    return Flux.fromIterable(hechos)
            .doOnNext(hechoRepository::guardar)
            .then(Mono.just(hechos));
  }

  @Override
  public Mono<Void> refrescarColecciones() {
    return Flux.concat(
                    serviceEstatica.obtenerHechosEstatica()
                            .flatMapMany(inputs -> ListaInputsToHechos(Mono.just(inputs), TipoOrigen.CARGA_DATASET)
                                    .flatMapMany(Flux::fromIterable)),
                    serviceDinamica.obtenerHechosDinamica()
                            .flatMapMany(inputs -> ListaInputsToHechos(Mono.just(inputs), TipoOrigen.CARGA_CONTRIBUYENTE)
                                    .flatMapMany(Flux::fromIterable))
            )
            .collectList()
            .flatMap(this::GuardarHechos)
            .doOnNext(hechos -> {
              List<Coleccion> colecciones = coleccionesRepository.buscarATodos();
              colecciones.forEach(coleccion -> coleccion.agregarHechos(hechos));
              colecciones.forEach(coleccionesRepository::actualizarColeccion);
              hechos.forEach(hecho -> hecho.setProcesado(true));
              hechos.forEach(hechoRepository::actualizar);
            })
            .onErrorResume(e -> {
              // Logger del error
              return Mono.empty();
            })
            .then();
  }

  @Override
  public List<HechoOutputDTO> obtenerHechosDeColeccion(Coleccion coleccion) {
    return coleccion.getHechos().stream().map(this::hechoToDTO).toList();
  }


  @Override
  public List<HechoOutputDTO> buscarHechos() {
    var hechos = this.hechoRepository.buscarATodos();
    return hechos.stream().map(this::hechoToDTO).toList();
  }

  @Override
  public HechoOutputDTO buscarHechoPorID(Long hecho_id) {
    var hecho = this.hechoRepository.buscarID(hecho_id);
    return hechoToDTO(hecho);
  }

  public HechoOutputDTO hechoToDTO(Hecho hecho){
    return new HechoOutputDTO(
            hecho.getId().toString(), hecho.getTitulo(), hecho.getDescripcion(), hecho.getCategoria().getTipo(),
            Double.toString(hecho.getUbicacion().getLatitud()), Double.toString(hecho.getUbicacion().getLongitud()),
            hecho.getFechaDelHecho().format(DateTimeFormatter.ISO_DATE_TIME), hecho.getFechaDeCarga().format(DateTimeFormatter.ISO_DATE_TIME));

  }


  // El admin acepta la solicitudDeEliminacion que involucra al hecho.
// Entonces, el FRONTEND envía el json con la info del hecho a eliminar
// Acá nos interesa el id del hecho, que nos va a llegar por el controller del Agregador.
  @Override
  public void eliminarHecho(Long hechoId) {
    var hecho = this.hechoRepository.buscarID(hechoId);
    hecho.setEliminado(true);
    this.hechoRepository.actualizar(hecho);
  }

  public ContenidoMultimedia mapperContenidoMultimedia (ContenidoMultimediaDTO dto){
    ContenidoMultimedia contenidoMultimedia= new ContenidoMultimedia();

    contenidoMultimedia.setRuta(dto.getRuta());
    TipoMultimedia tipo = TipoMultimedia.valueOf(dto.getTipo().toUpperCase());
    contenidoMultimedia.setTipo(tipo);

    return contenidoMultimedia;
  }

}


