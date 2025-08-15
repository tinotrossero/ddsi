package __tpa_mi_no_grupo_07.models.entities.Fuentes;


import java.util.List;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import lombok.Getter;
import lombok.Setter;

public class Fuente {
    @Getter
    @Setter
    private Long id;
    private String nombre;
    @Getter
    private TipoFuente tipo;
    @Getter
    private String ruta;
    //@Getter
    //@Setter
    //private List<Hecho> hechos;
    @Setter
    @Getter
    private ImportadorFuente importadorAdapter;



    public Fuente(String nombre, TipoFuente proxy, String ruta) {
        this.nombre = nombre;
        this.tipo = proxy;
        this.ruta = ruta;
   //     this.hechos = new ArrayList<>();
    }

    public Fuente(String nombre, String ruta) {
        this.nombre = nombre;
        this.tipo = TipoFuente.ESTATICA;
        this.ruta = ruta;
     //   this.hechos = new ArrayList<>();
    }

    public Fuente(String nombre, TipoFuente tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
     //   this.hechos = new ArrayList<>();
    }

    public List<Hecho> importarFuente(){
        return this.importadorAdapter.importarFuente(this);
    }
//    public String getRuta() {
//        return ruta;
//    }
    //public void importarFuente(){
       // this.setHechos(this.importadorAdapter.importarFuente(this));
    //}

//    public List<Hecho> getHechos(){
//        return this.hechos;
//    }

//    public void setHechos(List<Hecho> i_hechos){
//        this.hechos = i_hechos;
//    }
// Importar fuente no podriamos hacer que devuelva una lista de hechos?

	// public void setImportadorAdapter(ImportadorFuente importador) {
	// 	// TODO Auto-generated method stub
	// 	this.importadorAdapter = importador;
	// }
}

