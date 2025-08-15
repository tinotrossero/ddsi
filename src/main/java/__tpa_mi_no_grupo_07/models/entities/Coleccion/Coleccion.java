package __tpa_mi_no_grupo_07.models.entities.Coleccion;

import lombok.Getter;
import lombok.Setter;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
public class Coleccion {
    private Long id;
    private String handle;
    private List<Hecho> hechos;
    private List<Long> hechosId;
    private String titulo;
    private String descripcion;
    private CriterioDePertenencia criterioDePertenencia;

// TODO. El administrador podria crear la coleccion sin haberle asignado hechos?
    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<>();
        this.hechosId = new ArrayList<>();
    }
    public Coleccion(String titulo, String descripcion, List<Long> hechosId, CriterioDePertenencia criterio) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterio;
        this.hechosId = new ArrayList<>();
        this.hechos = new ArrayList<>();
    }
    public Coleccion( String titulo, String descripcion, CriterioDePertenencia criterio) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterio;
        this.hechosId = new ArrayList<>();
        this.hechos = new ArrayList<>();
    }

    public void agregarHechos(List<Hecho> hechos){
        List<Hecho> cumplenCriterio = criterioDePertenencia.cumpleCriterio(hechos)
                .stream().filter(hecho -> !hecho.getEliminado()).toList();
        this.hechos.addAll(cumplenCriterio);
    }
    public void agregarHecho(Hecho hecho){
        if(!hecho.getEliminado()){
            this.hechos.add(hecho);
        }
    }
    public List<Hecho> filtrado(CriterioDePertenencia criterioDePertenencia){
        List<Hecho> hechosAFiltrar = hechos;
        return criterioDePertenencia.cumpleCriterio(hechosAFiltrar);
    }
    public String generarHandle(Long id) {
        return String.format("COL%05d", id);  // Ej: COL00001
    }
    public List<Hecho> getHechos() {
        return hechos.stream().filter(hecho -> !hecho.getEliminado()).collect(Collectors.toList());
    }

}
