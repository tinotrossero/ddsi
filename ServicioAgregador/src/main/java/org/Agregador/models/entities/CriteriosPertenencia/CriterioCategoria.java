package org.Agregador.models.entities.CriteriosPertenencia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.Agregador.models.entities.Coleccion.Categoria;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.List;

@Entity
@Getter
@NoArgsConstructor
@DiscriminatorValue("categoria")
public class CriterioCategoria extends CriterioPertenencia {

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "categoria_id")
  private Categoria categoria;



  public CriterioCategoria(Categoria categoria) {
    this.categoria = categoria;
  }

  @Override
  public List<Hecho> cumpleCriterio(List<Hecho> hechos) {
    return hechos.stream()
            .filter(hecho -> hecho.getCategoria().equals(this.categoria))
            .toList();
  }

  @Override
  public Boolean cumpleCriterio(Hecho hecho) {
    return hecho.getCategoria().getId().equals(this.categoria.getId());
  }

    @Override
    public void aniadirDescripcion() {
        this.descripcion = "Tipo: " + categoria.getTipo();
    }
}
