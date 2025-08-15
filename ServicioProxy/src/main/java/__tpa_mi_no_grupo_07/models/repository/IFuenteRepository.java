package __tpa_mi_no_grupo_07.models.repository;

import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;

public interface IFuenteRepository {
    public void guardar(Fuente fuente);
    public void borrar(Fuente fuente);
}
