package org.Agregador.models.repository;

import org.Agregador.models.entities.Usuario.Administrador;

import java.util.List;

public interface IAdministradorRepository {
    void guardar(Administrador administrador);
    void guardar(List<Administrador> listaAdministradores);
    List<Administrador> buscarATodos();
    Administrador buscarID(Long id);
    void actualizar(Administrador administradorActualizado);
    Administrador buscarPorUsuario(Long idUsuario);
    Administrador buscarAlAzar();
}