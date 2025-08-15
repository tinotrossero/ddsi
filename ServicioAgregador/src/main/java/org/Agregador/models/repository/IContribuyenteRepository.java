package org.Agregador.models.repository;

import org.Agregador.models.entities.Usuario.Contribuyente;
import org.Agregador.models.entities.Usuario.Usuario;

import java.util.List;

public interface IContribuyenteRepository {
    public void guardar(Contribuyente contribuyente);
    public void guardar(List<Contribuyente> listaContribuyentes);
    public List<Contribuyente> buscarATodos();
    public Contribuyente buscarID(Long id);
    public void actualizar(Contribuyente contribuyenteActualizado);
    public Contribuyente buscarPorUsuario(Long idUsuario);
}
