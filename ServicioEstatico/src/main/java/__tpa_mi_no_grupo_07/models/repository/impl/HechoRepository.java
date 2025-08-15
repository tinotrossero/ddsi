package __tpa_mi_no_grupo_07.models.repository.impl;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.TipoFuente;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;


@Repository
public class HechoRepository implements IHechoRepository {
    
    private List<Hecho> hechos;
    private final AtomicLong idGenerator = new AtomicLong(1);
    public HechoRepository(){
        this.hechos = new ArrayList<>();
    }

    //    @Override
//    public Hecho buscarPor(Long id){
//        return this.hechos.stream().
//                filter(hecho -> hecho.getId().equals(id)).
//                findFirst().
//                orElse(null);
//    }


    @Override
    public void guardar(Hecho hecho) {
        if(hecho.getId()==null){
        hecho.setId(idGenerator.getAndIncrement());
        this.hechos.add(hecho);
        }
    }

    @Override
    public void guardar(List<Hecho> listaHechos) {
        listaHechos.forEach(hecho -> guardar(hecho));
    }

    @Override
    public void borrar_por_ID(Long hecho_id) {
        this.hechos.stream().filter( hecho -> Objects.equals(hecho.getId(), hecho_id)).findFirst()
                .ifPresent( hecho -> {hecho.setEliminado(true);});
    }

    @Override
    public List<Hecho> buscarATodos() {
        return this.hechos.stream().filter(hecho -> !hecho.getEliminado()).toList();
    }

    @Override
    public List<Hecho> buscarPorFuente(String fuente_id) {
        return this.hechos.stream().filter(hecho -> Objects.equals(hecho.getFuente().getId(), Integer.parseInt(fuente_id))).toList();
    }

    @Override
    public Hecho buscarID(Long id) {
        return hechos.stream().filter(hecho -> Objects.equals(hecho.getId(), id) && !hecho.getEliminado())
            .findFirst()
            .orElse(null);
    }

    @Override
    public List<Hecho> buscarNoProcesados(){
        return this.hechos.stream().filter(hecho -> Objects.equals(hecho.getProcesado(),false)).toList();
    }

    @Override
    public void actualizar(Hecho hechoActualizado) {
        for (int i = 0; i < hechos.size(); i++) {
            Hecho hechoExistente = hechos.get(i);
            if (Objects.equals(hechoExistente.getId(), hechoActualizado.getId())) {
                hechos.set(i, hechoActualizado);
                return;
            }
        }
        throw new NoSuchElementException("No se encontró un hecho con ID: " + hechoActualizado.getId());
    }

    @Override
    public Boolean buscarPorTipo( TipoFuente tipoFuente){
        return hechos.stream().anyMatch(hecho -> Objects.equals(hecho.getFuente().getTipo(), tipoFuente));
    }

    public List<Hecho> devuelveHechos(List<Long> hechosId){
        return hechosId.stream().map(this::buscarID).toList();
    }

}

