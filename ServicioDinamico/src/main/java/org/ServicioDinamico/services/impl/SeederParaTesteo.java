package org.ServicioDinamico.services.impl;



import org.ServicioDinamico.models.entities.Hechos.Hecho;
import org.ServicioDinamico.models.entities.Hechos.TipoOrigen;
import org.ServicioDinamico.models.entities.Hechos.Ubicacion;
import org.ServicioDinamico.models.repository.IHechoRepository;
import org.ServicioDinamico.services.ISeederParaTesteo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;


@Service
public class SeederParaTesteo implements ISeederParaTesteo, CommandLineRunner {
    @Autowired
    private IHechoRepository hechoRepository;

//    @Autowired
//    private ICategoriaRepository categoriaRepository;

    @org.springframework.beans.factory.annotation.Value("${app.seeder.limpiar_bd}")
    private boolean limpiar_bd;

    @Override
    public void init() {
        //Comentado asi no pisa lo ya existente
        // Borrar datos existentes si está habilitado
        if (limpiar_bd) {
            System.out.println(">>> SEEDER: Limpiando base de datos...");
            hechoRepository.deleteAll();
            System.out.println(">>> SEEDER: Base de datos limpiada");
        }

        // Crear 3 categorías
//        Categoria categoriaIncendio = new Categoria("Incendio");
//        Categoria categoriaInundacion = new Categoria("Inundación");
//        Categoria categoriaAccidente = new Categoria("Accidente");

//        categoriaRepository.save(categoriaIncendio);
//        categoriaRepository.save(categoriaInundacion);
//        categoriaRepository.save(categoriaAccidente);

        // Crear 3 hechos
        Ubicacion ubicacion1 = new Ubicacion(-34.6037, -58.3816); // Buenos Aires
        ubicacion1.setReferencia("Centro de Buenos Aires");
        Hecho hecho1 = new Hecho(
            "Incendio en edificio céntrico",
            "Se reporta incendio en edificio de oficinas en zona céntrica",
            "INCENDIO",
            new ArrayList<>(),
            ubicacion1,
            TipoOrigen.CARGA_CONTRIBUYENTE,
            LocalDateTime.now(),
                1L
        );
        hecho1.setValidado(true);

        Ubicacion ubicacion2 = new Ubicacion(-34.6158, -58.4333);
        ubicacion2.setReferencia("Avenida Rivadavia");
        Hecho hecho2 = new Hecho(
            "Inundación en avenida principal",
            "Calle inundada por rotura de caño maestro",
            "INUNDACION",
            new ArrayList<>(),
            ubicacion2,
            TipoOrigen.CARGA_CONTRIBUYENTE,
            LocalDateTime.now(),
                1L
        );
        hecho2.setValidado(true);

        Ubicacion ubicacion3 = new Ubicacion(-34.6092, -58.3842);
        ubicacion3.setReferencia("Autopista 9 de Julio");
        Hecho hecho3 = new Hecho(
            "Accidente de tránsito múltiple",
            "Choque en cadena en autopista durante hora pico",
            "ACCIDENTE",
            new ArrayList<>(),
            ubicacion3,
            TipoOrigen.CARGA_CONTRIBUYENTE,
            LocalDateTime.now(),
                1L
        );
        hecho3.setValidado(true);

        hechoRepository.save(hecho1);
        hechoRepository.save(hecho2);
        hechoRepository.save(hecho3);

        System.out.println(">>> SEEDER: Se crearon 3 categorías y 3 hechos");
        System.out.println(">>> Total de hechos: " + hechoRepository.count());
    }

    @Override
    public void run(String... args) throws Exception {
        this.init();
    }
}
