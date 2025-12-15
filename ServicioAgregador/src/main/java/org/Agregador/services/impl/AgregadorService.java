package org.Agregador.services.impl;

import org.Agregador.models.dtos.ContenidoMultimediaDTO;
import org.Agregador.models.dtos.input.HechoDinamicoDTO;
import org.Agregador.models.dtos.input.HechoEstaticoDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.entities.Usuario.Usuario;
import org.Agregador.models.repository.*;

import org.Agregador.services.IAServiceDinamica;
import org.Agregador.services.IAServiceEstatica;
import org.Agregador.services.IAgregadorService;
import org.springframework.stereotype.Service;
import org.Agregador.helpers.NormalizadorStrings;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Service
public class AgregadorService implements IAgregadorService {
      private final IHechoRepository hechoRepository;

      private final IColeccionesRepository coleccionesRepository;

      public ICategoriaRepository categoriaRepository;

      public IAServiceDinamica serviceDinamica;

      public IAServiceEstatica serviceEstatica;

      public IUsuarioRepository usuarioRepository;

      public NormalizadorStrings normalizador;
      public IFuenteRepository fuenteRepository;


      // Dependencias inmutables; Mejor testeabilidad; Trata el warning 'field injection not recommended'
      public AgregadorService(IHechoRepository hechoRepository, IColeccionesRepository coleccionesRepository, IAServiceEstatica serviceEstatica,
                             IAServiceDinamica serviceDinamica, ICategoriaRepository categoriaRepository, NormalizadorStrings normalizador, IFuenteRepository fuente, IUsuarioRepository usuarioRepository) {
        this.hechoRepository = hechoRepository;
        this.coleccionesRepository = coleccionesRepository;
        this.categoriaRepository = categoriaRepository;
        this.normalizador = normalizador;
        this.serviceDinamica = serviceDinamica;
        this.serviceEstatica = serviceEstatica;
        this.fuenteRepository = fuente;
        this.usuarioRepository = usuarioRepository;

      }

      public Mono<List<Hecho>> InputsEstaticaToHechos(Mono<List<HechoEstaticoDTO>> dtos, TipoOrigen tipoOrigen) {
          return dtos
                  .flatMapMany(Flux::fromIterable)
                  .map(input -> InputEstaticaToHecho(input, tipoOrigen))
                  .collectList();
      }
      public Hecho InputEstaticaToHecho(HechoEstaticoDTO dto, TipoOrigen tipoOrigen) {
          Categoria categoria;
          Categoria nula;
          String titulo = Optional.ofNullable(dto.getTitulo()).map(normalizador::normalizar).orElse(null);
          String descr = Optional.ofNullable(dto.getDescripcion()).map(normalizador::normalizar).orElse(null);
//          String tipoCategoria = Optional.ofNullable(dto.getCategoria())
//                  .map(normalizador::normalizar)
//                  .orElse(null);
          String tipoCategoria = normalizador.normalizar(dto.getCategoria());
        //  System.out.println("LA CATEGORIA DE " + dto.getTitulo() + " TIENE ESTE NOMBRE " + dto.getCategoria());
          // vamos a aceptar hechos con categoría nula pero los vamos a ocultar con el flag eliminado, dando la posibilidad de que el admin los categorice.
          if(tipoCategoria == null){
              System.out.println("El hecho será catalogado como SIN CATEGORIA. El titulo del hecho es: " + dto.getTitulo());
              if(!categoriaRepository.existsByTipo("SIN CATEGORIA")) {
                  nula = new Categoria("SIN CATEGORIA");
                  categoriaRepository.save(nula);
              }
              tipoCategoria = "SIN CATEGORIA";
          }
          else if(!categoriaRepository.existsByTipo(tipoCategoria)) {
              categoria = new Categoria(tipoCategoria);
              categoriaRepository.save(categoria);
          }
          //System.out.println("ESTOY A PUNTO DE ROMPER EN ESTATICA" );

          Ubicacion ubicacion = new Ubicacion(dto.getLatitud(), dto.getLongitud());
          ubicacion.calcularProvincia();

          LocalDateTime fechaDelHecho = Optional.ofNullable(dto.getFecha_hecho())
                  .map(LocalDateTime::parse)
                  .orElse(LocalDateTime.now());
        //  System.out.println("LA FECHA DE " + dto.getTitulo() + " ES ESTA " + dto.getFecha_hecho());

          LocalDateTime fechaDeCarga = Optional.ofNullable(dto.getCreated_at())
                  .map(LocalDateTime::parse)
                  .orElse(LocalDateTime.now());
          LocalDateTime fechaActualizacion = Optional.ofNullable(dto.getUpdated_at())
                  .map(LocalDateTime::parse)
                  .orElse(null);
          Fuente fuente = fuenteRepository.findByIdExternoAndTipoFuente(dto.getFuente_id(), TipoFuente.ESTATICA);


          //TODO ELIMINAR CUANDO FUNCIONE

          if (fuente == null) {
              System.out.println(
                      "[InputEstaticaToHecho] WARNING: No se encontró fuente ESTÁTICA con id="
                              + dto.getFuente_id()
                              + " para el hecho: '" + dto.getTitulo() + "'"
              );
          } else {
              System.out.println(
                      "[InputEstaticaToHecho] Fuente asignada:" +
                              " id=" + fuente.getId() +
                              " | nombre=" + fuente.getNombre() +
                              " | tipo=" + fuente.getTipoFuente() +
                              " | para hecho='" + dto.getTitulo() + "'"
              );
          }

          //System.out.println("NO ROMPO PORQUE ACEPTO NULLS, GIL" );
          return new Hecho(null,titulo, descr, categoriaRepository.findByTipo(tipoCategoria).get(), ubicacion, tipoOrigen, fechaDelHecho, fechaDeCarga, fechaActualizacion, fuente);

      }


    public Hecho InputDinamicaToHecho(HechoDinamicoDTO dto, TipoOrigen tipoOrigen) {
        Categoria categoria = null;
        Categoria nula;
        Usuario usuario;
//        if(hechoRepository.obtenerIdHechoDinamico(dto.getId()) != null){
//            // Si entra acá, significa que el hecho que llega es una nueva versión de uno que YA FUE cargado.
//            Long idHechoDinamico = hechoRepository.obtenerIdHechoDinamico(dto.getId());
//            hechoRepository.borrarPorIdDinamico(idHechoDinamico);
//        }

//        if (hechoRepository.obtenerIdHechoDinamico(dto.getId()) != null) {
//            hechoRepository.borrarPorIdDinamico(dto.getId()); // borrado logico
//        }
        //INTENTO FINAL, PROBAR
        if (hechoRepository.obtenerIdHechoDinamico(dto.getId()) != null) {
            Hecho hechoEditado = hechoRepository.findByIdExternoAndFuente_TipoFuente(dto.getId(),TipoFuente.DINAMICA).get();
            String titulo = Optional.ofNullable(dto.getTitulo()).map(normalizador::normalizar).orElse(null);
            String descr = Optional.ofNullable(dto.getDescripcion()).map(normalizador::normalizar).orElse(null);
            hechoEditado.setTitulo(titulo);
            hechoEditado.setDescripcion(descr);
            List<ContenidoMultimedia> nuevosContenidos = Optional.ofNullable(dto.getCmDTO()).orElse(Collections.emptyList())
                    .stream()
                    .map(this::mapperContenidoMultimedia)
                    .toList();

            System.out.println("[InputDinamicaToHecho] Hecho dinámico existente idExterno=" + dto.getId()
                    + " | cmDTO size=" + (dto.getCmDTO() == null ? 0 : dto.getCmDTO().size())
                    + " | rutas=" + (dto.getCmDTO() == null ? "[]" : dto.getCmDTO().stream().map(ContenidoMultimediaDTO::getRuta).toList()));

            // Reemplazar multimedia para reflejar cambios de la fuente dinámica
            hechoEditado.setContenidosMultimedia(new ArrayList<>(nuevosContenidos));
            hechoRepository.save(hechoEditado);
            return hechoEditado;
        }
        String titulo = Optional.ofNullable(dto.getTitulo()).map(normalizador::normalizar).orElse(null);
        String descr = Optional.ofNullable(dto.getDescripcion()).map(normalizador::normalizar).orElse(null);
        String tipoCategoria = Optional.ofNullable(dto.getCategoria())
                .map(normalizador::normalizar)
                .orElse(null);

        if(tipoCategoria == null){
            System.out.println("El hecho será catalogado como SIN CATEGORIA. El titulo del hecho es: " + dto.getTitulo());
            if(!categoriaRepository.existsByTipo("SIN CATEGORIA")) {
                nula = new Categoria("SIN CATEGORIA");
                categoriaRepository.save(nula);
            }
            tipoCategoria = "SIN CATEGORIA";
        }
        else if(!categoriaRepository.existsByTipo(tipoCategoria)) {
            categoria = new Categoria(tipoCategoria);
            categoriaRepository.save(categoria);
        }

        Ubicacion ubicacion = new Ubicacion(dto.getLatitud(), dto.getLongitud(), dto.getReferencia());
        ubicacion.calcularProvincia();

        LocalDateTime fechaDelHecho = Optional.ofNullable(dto.getFechaDelHecho())
                .map(LocalDateTime::parse)
                .orElse(LocalDateTime.now());
        LocalDateTime fechaDeCarga = Optional.ofNullable(dto.getFechaDeCarga())
                .map(LocalDateTime::parse)
                .orElse(LocalDateTime.now());
        LocalDateTime fechaActualizacion = Optional.ofNullable(dto.getFechaDeActualizacion())
                .map(LocalDateTime::parse)
                .orElse(null);

        List<ContenidoMultimedia> contenidosMultimedia = Optional.ofNullable(dto.getCmDTO()).orElse(Collections.emptyList())
                .stream()
                .map(this::mapperContenidoMultimedia)
                .toList();
        System.out.println("[InputDinamicaToHecho] Nuevo hecho dinámico idExterno=" + dto.getId()
                + " | cmDTO size=" + contenidosMultimedia.size()
                + " | rutas=" + contenidosMultimedia.stream().map(ContenidoMultimedia::getRuta).toList());
        if(dto.getId_usuario() == null)
            usuario = null;
        else
            usuario = usuarioRepository.findById(dto.getId()).get();

        Fuente fuenteDinamica = obtenerOCrearFuenteDinamica();

        //TODO ELIMINAR CUANDO FUNCIONE
        if (fuenteDinamica == null) {
            System.out.println(
                    "[InputDinamicaToHecho] ERROR: No se pudo obtener ni crear la fuente DINÁMICA " +
                            "para el hecho dinámico con id=" + dto.getId() +
                            " | título='" + dto.getTitulo() + "'"
            );
        } else {
            System.out.println(
                    "[InputDinamicaToHecho] Fuente dinámica asignada:" +
                            " id=" + fuenteDinamica.getId() +
                            " | nombre=" + fuenteDinamica.getNombre() +
                            " | tipo=" + fuenteDinamica.getTipoFuente() +
                            " | para hecho dinámico='" + dto.getTitulo() + "'"
            );
        }

        return new Hecho(dto.getId(), titulo, descr, categoriaRepository.findByTipo(tipoCategoria).get(), ubicacion ,tipoOrigen, fechaDelHecho, fechaDeCarga,  fechaActualizacion,  contenidosMultimedia, fuenteDinamica, usuario);


    }

    public Mono<List<Hecho>> InputsDinamicaToHechos(Mono<List<HechoDinamicoDTO>> dtos, TipoOrigen tipoOrigen) {
        return dtos
                .flatMapMany(Flux::fromIterable)
                .map(input -> InputDinamicaToHecho(input, tipoOrigen))
                .collectList();
    }



    private Mono<Void> GuardarHechos(List<Hecho> hechos) {
        final int LOG_EVERY = 50;  // loguear cuando id % 50 == 0

        return Mono.fromRunnable(() -> {

                    for (Hecho hecho : hechos) {

                        // 🔹 Si ya existe en DB, NO volver a persistirlo
                        Hecho hechoPersistido = (hecho.getId() != null)
                                ? hecho
                                : hechoRepository.save(hecho);

                        Long id = hechoPersistido.getId();

                        // SOLO LOGUEAR SI EL ID ES MÚLTIPLO DE 50
                        if (id != null && id % LOG_EVERY == 0) {
                            System.out.println(
                                    "[GuardarHechos] Hecho ID=" + id +
                                            " | Fuente=" + hechoPersistido.getFuente().getId()
                            );
                        }

                        // 🔹 Reagregar a colecciones según criterio
                        List<Coleccion> colecciones = coleccionesRepository.findAll();
                        colecciones.forEach(c -> c.agregarHecho(hechoPersistido));
                        coleccionesRepository.saveAll(colecciones);

                        // 🔹 Marcar como procesado
                        hechoPersistido.setProcesado(true);
                        hechoRepository.save(hechoPersistido);
                    }

                }).subscribeOn(Schedulers.boundedElastic()) // 🚨 JPA SIEMPRE ACÁ
                .then();
    }





    @Override
    public Mono<Void> refrescarColecciones() {
        System.out.println(">>> Iniciando refrescarColecciones");

        Flux<Hecho> dinamicaFlux = serviceDinamica.obtenerHechosDinamica()
                .doOnSubscribe(sub -> System.out.println(">>> Solicitando hechos a DINÁMICA"))
                .doOnNext(inputs -> System.out.println(">>> Llegaron " + inputs.size() + " inputs de DINÁMICA"))
                .flatMapMany(inputs -> InputsDinamicaToHechos(Mono.just(inputs), TipoOrigen.CARGA_CONTRIBUYENTE)
                        .flatMapMany(Flux::fromIterable))
                .onErrorResume(e -> {
                    System.err.println("Error al obtener hechos DINÁMICA: " + e.getMessage());
                    e.printStackTrace();
                    return Flux.empty(); // ignora error, no rompe
                });

        Flux<Hecho> estaticaFlux = serviceEstatica.obtenerHechosEstatica()
                .doOnSubscribe(sub -> System.out.println(">>> Solicitando hechos a ESTÁTICA"))
                .doOnNext(inputs -> System.out.println(">>> Llegaron " + inputs.size() + " inputs de ESTÁTICA"))
                .flatMapMany(inputs -> InputsEstaticaToHechos(Mono.just(inputs), TipoOrigen.CARGA_DATASET)
                        .flatMapMany(Flux::fromIterable))
                .onErrorResume(e -> {
                    System.err.println("Error al obtener hechos ESTÁTICA: " + e.getMessage());
                    e.printStackTrace();
                    return Flux.empty(); // ignora error, no rompe
                });



        return Flux.concat(dinamicaFlux, estaticaFlux)
                .collectList()
                .doOnNext(hechos -> System.out.println(">>> Total de hechos a guardar: " + hechos.size()))
                .flatMap(this::GuardarHechos)
                .doOnSuccess(unused -> System.out.println(">>> GuardarHechos completado"))
                .onErrorResume(e -> {
                    System.err.println("Error en refrescarColecciones: " + e.getMessage());
                    e.printStackTrace();
                    return Mono.empty();
                });
    }


  // El admin acepta la solicitudDeEliminacion que involucra al hecho.
// Entonces, el FRONTEND envía el json con la info del hecho a eliminar
// Acá nos interesa el id del hecho, que nos va a llegar por el controller del Agregador.
//  @Override
//  public void eliminarHecho(Long hechoId) {
//    var hecho = this.hechoRepository.buscarID(hechoId);
//    hecho.setEliminado(true);
//    this.hechoRepository.actualizar(hecho);
//  }

  public ContenidoMultimedia mapperContenidoMultimedia (ContenidoMultimediaDTO dto){
    ContenidoMultimedia contenidoMultimedia= new ContenidoMultimedia();

    contenidoMultimedia.setRuta(dto.getRuta());
    TipoMultimedia tipo = TipoMultimedia.valueOf(dto.getTipo().toUpperCase());
    contenidoMultimedia.setTipo(tipo);

    System.out.println("[mapperContenidoMultimedia] ruta=" + dto.getRuta() + " | tipo=" + dto.getTipo());

    return contenidoMultimedia;
  }


  //AUX
  private Fuente obtenerOCrearFuenteDinamica() {
      // Intentamos buscar la fuente dinámica existente
      Fuente fuente = fuenteRepository.obtenerFuenteDinamica();

      if (fuente != null) {
          System.out.println("[FuenteDinámica] Se encontró fuente dinámica existente. ID="
                  + fuente.getId() + " | nombre=" + fuente.getNombre());
          return fuente;
      }

      // Si no existe, la creamos
      System.out.println("[FuenteDinámica] No existe fuente dinámica, creando una nueva...");

      Fuente nueva = new Fuente(TipoFuente.DINAMICA, "FUENTE DINAMICA");
      // si querés usar idExterno en algo, podés setearlo acá
      // nueva.setIdExterno( ... );

      nueva = fuenteRepository.save(nueva);

      System.out.println("[FuenteDinámica] Fuente dinámica creada. ID="
              + nueva.getId() + " | nombre=" + nueva.getNombre());

      return nueva;
  }




}
