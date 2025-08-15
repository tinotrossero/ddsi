package org.Agregador.models.repository.impl;

import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Usuario.Usuario;
import org.Agregador.models.repository.IUsuarioRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UsuarioRepository implements IUsuarioRepository {
    private List<Usuario> usuarios;
    private final AtomicLong idGenerator = new AtomicLong(1);
    public UsuarioRepository(){
        this.usuarios = new ArrayList<>();
    }


    @Override
    public void guardar(Usuario usuario) {
        if(usuario.getId()!=null){
            usuario.setId(idGenerator.getAndIncrement());
            this.usuarios.add(usuario);
            //TODO VERIFICAR QUE NO HAYA  nombreUsuario REPETIDO!!!
        }
    }

    @Override
    public void guardar(List<Usuario> listaUsuarios) {
        usuarios.addAll(listaUsuarios);
        //TODO VERIFICAR QUE NO HAYA  nombreUsuario REPETIDO!!!
    }



    @Override
    public List<Usuario> buscarATodos() {
        return this.usuarios.stream().toList();
    }

    @Override
    public Usuario buscarID(Long id) {
        return usuarios.stream().filter(usuario -> Objects.equals(usuario.getId(), id))
                .findFirst()
                .orElse(null);
    }



    @Override
    public void actualizar(Usuario usuarioActualizado) {
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario usuarioExistente = usuarios.get(i);
            if (Objects.equals(usuarioExistente.getId(), usuarioActualizado.getId())) {
                usuarios.set(i, usuarioActualizado);
                return;
            }
        }
        throw new NoSuchElementException("No se encontró un usuario con ID: " + usuarioActualizado.getId());
    }
    @Override
    public Usuario buscarPorNombreUsuario(String nombreUsuario) {
        return usuarios.stream().filter(usuario -> Objects.equals(usuario.getNombreUsuario(), nombreUsuario))
                .findFirst()
                .orElse(null);
    }
}


