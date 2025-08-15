package __tpa_mi_no_grupo_07.models.repository;

import java.util.List;

import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;

public interface IFuenteRepository {
    public Long guardar(Fuente fuente);
    public void borrar(Fuente fuente);
    public List<Fuente> buscarATodos();
}
