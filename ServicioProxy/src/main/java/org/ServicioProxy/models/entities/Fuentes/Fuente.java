package org.ServicioProxy.models.entities.Fuentes;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Entity
//@Table(name = "fuente")
public class Fuente {

    //@Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@Column(name = "nombre", nullable = false)
    private String nombre;

    //@Enumerated(EnumType.STRING)
    private TipoFuente tipo;

    //@Column(name = "ruta", nullable = false)
    private String ruta;

    //@Convert(converter = ImportadorFuenteConverter.class)
    private ImportadorFuente importadorAdapter;



    public Fuente(String nombre,String ruta) {
        this.nombre = nombre;
        this.tipo = TipoFuente.PROXY;
        this.ruta = ruta;
   //     this.hechos = new ArrayList<>();
    }

    public Fuente(String nombre, TipoFuente tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
     //   this.hechos = new ArrayList<>();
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

