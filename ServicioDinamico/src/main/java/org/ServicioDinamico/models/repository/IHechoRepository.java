package org.ServicioDinamico.models.repository;

import java.util.List;
import org.ServicioDinamico.models.entities.Hechos.Hecho;
public interface IHechoRepository {
    public void guardar(Hecho hecho);
    public void guardar(List<Hecho> listaHechos);
    public void borrar_por_ID(Long hecho_id);
    public List<Hecho> buscarATodos();
    public Hecho buscarID(Long id);
    public List<Hecho> buscarNoProcesados();
    public void actualizar(Hecho hechoActualizado);
}