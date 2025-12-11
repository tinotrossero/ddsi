package org.Agregador.services.impl;

import org.Agregador.models.dtos.input.NombreFuenteDTO;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.entities.CriteriosPertenencia.*;
import org.Agregador.models.repository.*;
import org.Agregador.services.IFuenteService;
import org.Agregador.services.ISeederParaTesteo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeederService implements ISeederParaTesteo, CommandLineRunner {
    @Autowired
    private IColeccionesRepository coleccionesRepository;
    @Autowired
    private IFuenteRepository fuenteRepository;
    @Autowired
    private IConsensoRepository consensoRepository;
    @Autowired
    private ICriterioDePertenenciaRepository criterioDePertenenciaRepository;
    @Autowired
    private ICategoriaRepository categoriaRepository;
    @Autowired
    private IFuenteService fuenteService;
    @Autowired
    private IHechoRepository hechoRepository;
//    @org.springframework.beans.factory.annotation.Value("${app.seeder.limpiar_bd}")
//    private boolean limpiar_bd;

    @Override
    public void init() {

//        if (limpiar_bd) {
//            System.out.println(">>> SEEDER: Limpiando base de datos...");
//
//            coleccionesRepository.deleteAll();
//            hechoRepository.deleteAll();
//            fuenteRepository.deleteAll();
//            criterioDePertenenciaRepository.deleteAll();
//            categoriaRepository.deleteAll();
//            System.out.println(">>> SEEDER: Base de datos limpiada");
//        }

        // 1. Guardar categorías primero
//          Categoria incendio = new Categoria("INCENDIO");
//         Categoria rafagas = new Categoria("RAFAGAS DE MAS DE 100 KM/H");
//        categoriaRepository.saveAll(List.of(incendio, rafagas));
////        System.out.println("EL ID DE LA CATEGORÍA RAFAGAS ES: " + rafagas.getId());
////
////        // 2. Crear fuentes (se guardarán automáticamente por cascade al guardar las colecciones)
//        Fuente desastres_naturales_csv = new Fuente(TipoFuente.ESTATICA, "desastres_naturales_argentina.csv");
//        Fuente desastres_sanitarios_csv = new Fuente(TipoFuente.ESTATICA, "desastres_sanitarios_contaminacion_argentina.csv");
//        fuenteRepository.save(desastres_sanitarios_csv);
//        fuenteRepository.save(desastres_naturales_csv);
//        Fuente fuente_dinamica = new Fuente(TipoFuente.DINAMICA);
//
//        // 3. Crear criterios
        LocalDateTime fecha_inicial_2 = LocalDateTime.parse("2025-01-01T00:00:00");
        LocalDateTime fecha_final_2 = LocalDateTime.parse("2025-12-31T23:59:59");
        CriterioFecha criterioFecha_2 = new CriterioFecha(fecha_inicial_2, fecha_final_2);
        criterioFecha_2.aniadirDescripcion();
        criterioDePertenenciaRepository.save(criterioFecha_2);

        LocalDateTime fecha_inicial = LocalDateTime.parse("2007-01-01T00:00:00");
        LocalDateTime fecha_final = LocalDateTime.parse("2007-12-31T23:59:59");
        CriterioFecha criterioFecha = new CriterioFecha(fecha_inicial, fecha_final);
        criterioFecha.aniadirDescripcion();
        criterioDePertenenciaRepository.save(criterioFecha);

        Ubicacion ubiVCPaz = new Ubicacion(-31.4183, -64.49008, "Villa Carlos Paz", "Cordoba");
        CriterioUbicacion criterioUbiVCPaz = new CriterioUbicacion(ubiVCPaz, 50.0);
        criterioUbiVCPaz.aniadirDescripcion();
        criterioDePertenenciaRepository.save(criterioUbiVCPaz);

        Ubicacion ubiCABA = new Ubicacion(-34.61315, -58.37723, "CABA", "Ciudad Autónoma de Buenos Aires");
        CriterioUbicacion criterioUbiCABA = new CriterioUbicacion(ubiCABA, 50.0);
        criterioUbiCABA.aniadirDescripcion();
        criterioDePertenenciaRepository.save(criterioUbiCABA);

        Ubicacion ubiJujuy = new Ubicacion(-24.1928, -65.29342, "San Salvador de Jujuy", "Jujuy");
        CriterioUbicacion criterioUbiJujuy = new CriterioUbicacion(ubiJujuy, 100.0);
        criterioUbiJujuy.aniadirDescripcion();
        criterioDePertenenciaRepository.save(criterioUbiJujuy);


        CriterioTitulo tituloAlud = new CriterioTitulo("ALUD");
        tituloAlud.aniadirDescripcion();
        criterioDePertenenciaRepository.save(tituloAlud);

        CriterioTitulo tituloIncendio = new CriterioTitulo("INCENDIO");
        tituloIncendio.aniadirDescripcion();
        criterioDePertenenciaRepository.save(tituloIncendio);

        CriterioTitulo tituloInundacion = new CriterioTitulo("INUNDACION");
        tituloInundacion.aniadirDescripcion();
        criterioDePertenenciaRepository.save(tituloInundacion);




         //Fuente disiLab = new Fuente(TipoFuente.PROXY, "https://api-ddsi.disilab.ar/");
//        NombreFuenteDTO disiLab = new NombreFuenteDTO("https://api-ddsi.disilab.ar/public", "PROXY");
//        NombreFuenteDTO desastre_nat_csv = new NombreFuenteDTO("desastres_naturales_argentina.csv", "ESTATICA");
//        NombreFuenteDTO desastre_sanitario_csv = new NombreFuenteDTO("desastres_sanitarios_contaminacion_argentina.csv", "ESTATICA");
//         fuenteService.cargarFuentes(List.of(disiLab, desastre_sanitario_csv, desastre_nat_csv));
//        Fuente desastres_sanitarios_csv = new Fuente(TipoFuente.ESTATICA, "desastres_sanitarios_contaminacion_argentina.csv");

        Consenso mayoria_simple = new Consenso("MAYORIA_SIMPLE", "Al menos la mitad de las fuentes contienen el mismo hecho, se lo considera consensuado");
        Consenso mayoria_absoluta = new Consenso("MAYORIA_ABSOLUTA", "El hecho se considera válido cuando al menos dos tercios de las fuentes coinciden. ");
        Consenso  multiples_menciones = new Consenso("MULTIPLES_MENCIONES", "El hecho se considera válido cuando es mencionado por al menos 3 fuentes diferentes.");

        consensoRepository.save(mayoria_simple);
        consensoRepository.save(mayoria_absoluta);
        consensoRepository.save(multiples_menciones);
//
//
//        CriterioCompuesto criterioCompuesto = new CriterioCompuesto();
//        criterioCompuesto.addCriterio(criterioCategoria);
//        criterioCompuesto.addCriterio(criterioFecha);
//
    //    criterioDePertenenciaRepository.saveAll(List.of(criterioFecha, criterioFecha_2));
//
//        // 4. Crear colecciones y agregar fuentes
//        Coleccion coleccionUno = new Coleccion("Hechos- 2007", "Contiene todo tipo de hechos ocurridos en 2007 a nivel nacional", criterioFecha);
//        coleccionUno.agregarFuente(desastres_naturales_csv);
//        coleccionUno.agregarFuente(desastres_sanitarios_csv);
//
//        Coleccion coleccionDos = new Coleccion("RAFAGAS", "Contiene hechos historicos catalogados bajo la categoria 'RAFAGAS...'", criterioCategoria);
//        coleccionDos.agregarFuente(desastres_naturales_csv);
//
//        Coleccion coleccionTres = new Coleccion("RAFAGAS 2", "Contiene hechos historicos catalogados bajo la categoria 'RAFAGAS...'", criterioCategoria);
//        // Como no se agregó la fuente esta colección debería terminar vacía
//        coleccionUno.agregarFuente(desastres_sanitarios_csv);
//
//        Coleccion coleccionCuatro = new Coleccion("Rafagas en 2007.", "Contiene Vendavales ocurridos en el anio 2010", criterioCompuesto);
//        coleccionCuatro.agregarFuente(desastres_naturales_csv);
//
//        Coleccion coleccionCinco = new Coleccion("Hechos- 2025", "Contiene todo tipo de hechos ocurridos en 2025 a nivel nacional", criterioFecha_2);
//        coleccionCinco.agregarFuente(fuente_dinamica);
//        coleccionesRepository.save(coleccionCinco);

//        Coleccion coleccionSeis = new Coleccion("Incendio - 2025", "Contiene todo tipo de hechos ocurridos en 2025 a nivel nacional", criterioCategoria_incendio);
//        coleccionSeis.agregarFuente(fuente_dinamica);


//
//        // 5. Guardar colecciones
//        coleccionesRepository.saveAll(List.of(coleccionUno, coleccionDos, coleccionTres, coleccionCuatro, coleccionCinco, coleccionSeis));

//        NombreFuenteDTO desastre_nat_csv = new NombreFuenteDTO("desastres_naturales_argentina.csv", "ESTATICA");
//        NombreFuenteDTO desastre_proxy_csv = new NombreFuenteDTO("este_titulo_no_deberia_llegar.csv", "PROXY");
//        NombreFuenteDTO desastre_sanitario_csv = new NombreFuenteDTO("desastres_sanitarios_contaminacion_argentina.csv", "ESTATICA");
//        fuenteService.cargarFuentes(List.of(desastre_nat_csv, desastre_proxy_csv, desastre_sanitario_csv));
//
//
//
//
//        Ubicacion ubicacion = new Ubicacion(
//                -34.6037,       // latitud
//                -58.3816,       // longitud
//                "Buenos Aires"  // provincia
//        );
//        Long id = 123L;
//        Long id2= 124L;
//        String titulo = "Título de ejemplo";
//        String descr = "Descripción del hecho";
//        TipoOrigen tipoOrigen = TipoOrigen.CARGA_DATASET; // o el que corresponda
//        LocalDateTime fechaDelHecho = LocalDateTime.now();
//        LocalDateTime fechaDeCarga = LocalDateTime.now();
//        LocalDateTime fechaActualizacion = LocalDateTime.now();
//      //  Fuente fuente = new Fuente();
//
//        Hecho hecho = new Hecho(
//                id,
//                titulo,
//                descr,
//                incendio,
//                ubicacion,
//                tipoOrigen,
//                fechaDelHecho,
//                fechaDeCarga,
//                fechaActualizacion,
//                desastres_naturales_csv
//        );
//
//        hechoRepository.save(hecho);
//
//
//        Hecho hechoDos = new Hecho(
//                id2,
//                titulo,
//                descr,
//                incendio,
//                ubicacion,
//                tipoOrigen,
//                fechaDelHecho,
//                fechaDeCarga,
//                fechaActualizacion,
//                desastres_sanitarios_csv
//        );
//        hechoRepository.save(hechoDos);
//
//

        //// ESTO ES FUNDAMENTAL PARA Q SE PRECARGUEN LAS FUNETES ESTATICAS Q ESTAN YA EN LA SCARPETAS

    }

    @Override
    public void run(String... args) throws Exception {
        this.init();
    }
}
