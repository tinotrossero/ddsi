package __tpa_mi_no_grupo_07.models.repository;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.TipoFuente;

import java.util.List;

public interface IHechoRepository {
    // public Hecho buscarPor(Long id);
    public void guardar(Hecho hecho);
    public void guardar(List<Hecho> listaHechos);
    public void borrar_por_ID(Long hecho_id);
    public List<Hecho> buscarATodos();
    public Hecho buscarID(Long id);
    public List<Hecho> buscarPorFuente(String fuente_id);
    public List<Hecho> buscarNoProcesados();
    public void actualizar(Hecho hechoActualizado);
    public Boolean buscarPorTipo( TipoFuente tipoFuente);
    public List<Hecho> devuelveHechos(List<Long> id);

}