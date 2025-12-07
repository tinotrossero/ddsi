package org.Agregador.models.entities.CriteriosPertenencia;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@DiscriminatorValue("fecha")
public class CriterioFecha extends CriterioPertenencia {

  @Column
  private LocalDateTime fecha_inicial;

  @Column
  private LocalDateTime fecha_final;



  public CriterioFecha(LocalDateTime fecha_inicial, LocalDateTime fecha_final) {
    this.fecha_inicial = fecha_inicial;
    this.fecha_final = fecha_final;
  }

  @Override
  public void aniadirDescripcion(){
      this.descripcion = "Desde: " + fecha_inicial.toString() + " || " + " hasta: " + fecha_final.toString();
  }
  @Override
  public List<Hecho> cumpleCriterio(List<Hecho> hechos) {
    return hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isBefore(fecha_final) &&
            hecho.getFechaDelHecho().isAfter(fecha_inicial)).toList();
  }

  @Override
  public Boolean cumpleCriterio(Hecho hecho) {
    return hecho.getFechaDelHecho().isBefore(fecha_final) &&
            hecho.getFechaDelHecho().isAfter(fecha_inicial);
  }
}
