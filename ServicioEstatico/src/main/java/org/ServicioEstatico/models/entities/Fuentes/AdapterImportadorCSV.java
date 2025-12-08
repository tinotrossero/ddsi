package org.ServicioEstatico.models.entities.Fuentes;


import org.ServicioEstatico.models.entities.Coleccion.Categoria;
import org.ServicioEstatico.models.entities.Coleccion.Hecho;
import org.ServicioEstatico.models.entities.Coleccion.TipoOrigen;
import org.ServicioEstatico.models.entities.Coleccion.Ubicacion;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdapterImportadorCSV implements ImportadorFuente {
    ImportadorCSV importadorCSV;


    public AdapterImportadorCSV(){
        setImportadorCSV();
    }

    @Override
    public List<Hecho> importarFuente(Fuente fuente){
        //Traigo los datos crudos del CSV
    List<String[]> dataCSV =  this.importadorCSV.ImportarArchivoCSV(fuente.getRuta());

    List<Hecho> hechos = new ArrayList<>();
    
    // Salto la primera línea (headers) y proceso el resto
    for (int i = 1; i < dataCSV.size(); i++) {
        String[] fila = dataCSV.get(i);
        Hecho hecho = new Hecho(fila[0],
            fila[1],
            new Categoria(fila[2]),
            new Ubicacion(Double.parseDouble(fila[3]), Double.parseDouble(fila[4])),
            TipoOrigen.CARGA_DATASET,
            LocalDate.parse(fila[5], DateTimeFormatter.ofPattern("dd/MM/yyyy")).atStartOfDay(),
            fuente
        );
        
        hechos.add(hecho);
    }
    
    return hechos;
    }

    private void setImportadorCSV(){
        this.importadorCSV = new ImportadorCSV();
    }
}
