package org.Agregador.models.repository;

import org.Agregador.models.entities.Usuario.Usuario;

import java.util.List;

public interface IUsuarioRepository {

    public void guardar(Usuario usuario);
    public void guardar(List<Usuario> listaUsuarios);
    public List<Usuario> buscarATodos();
    public Usuario buscarID(Long id);
    public void actualizar(Usuario usuarioActualizado);
    public Usuario buscarPorNombreUsuario(String nombreUsuario);

}
