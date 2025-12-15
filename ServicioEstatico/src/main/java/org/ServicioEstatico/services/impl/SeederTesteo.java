package org.ServicioEstatico.services.impl;

import org.ServicioEstatico.models.entities.Fuentes.AdapterImportadorCSV;
import org.ServicioEstatico.models.entities.Fuentes.Fuente;
import org.ServicioEstatico.models.repository.IFuenteRepository;
import org.ServicioEstatico.services.IFuenteService;
import org.ServicioEstatico.services.ISeederTesteo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SeederTesteo implements ISeederTesteo {
    @Autowired
    IFuenteService fuenteService;
    @Autowired
    IFuenteRepository fuenteRepository;

    AdapterImportadorCSV adapterImportadorCSV = new AdapterImportadorCSV();

    @Override
    public void init() {

        String ruta = "desastres_naturales.csv";
        fuenteService.cargarFuente("Desastres Naturales",ruta);
        Fuente desastresNaturalesCSV = fuenteRepository.findFuenteByRuta(ruta);
        System.out.println("EL ID DE ESTA FUENTE ES: " +  desastresNaturalesCSV.getId());
        adapterImportadorCSV.importarFuente(desastresNaturalesCSV);
    }

    //@Override
    public void run(String... args) throws Exception {

        this.init();
    }
}
