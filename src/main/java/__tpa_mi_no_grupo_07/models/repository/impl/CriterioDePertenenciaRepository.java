package __tpa_mi_no_grupo_07.models.repository.impl;

import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioDePertenencia;
import __tpa_mi_no_grupo_07.models.repository.ICriterioDePertenenciaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class CriterioDePertenenciaRepository implements ICriterioDePertenenciaRepository {
    private List<CriterioDePertenencia> criterioDePertenencias;

    public CriterioDePertenenciaRepository(){
        this.criterioDePertenencias = new ArrayList<>();
    }

    @Override
    public void guardar(CriterioDePertenencia criterioDePertenencia) {
        this.criterioDePertenencias.add(criterioDePertenencia);
    }

    @Override
    public void borrar(CriterioDePertenencia criterioDePertenencia) {
        this.criterioDePertenencias.remove(criterioDePertenencia);
    }
    @Override
    public CriterioDePertenencia buscarID(Long id) {
        return criterioDePertenencias.stream().filter(criterioDePertenencia ->
                        Objects.equals(criterioDePertenencia.getId(), id))
                .findFirst()
                .orElse(null);
    }
}
