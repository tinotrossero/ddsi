package org.Agregador.models.repository.impl;

import org.Agregador.models.entities.Usuario.Administrador;
import org.Agregador.models.repository.IAdministradorRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class AdministradorRepository implements IAdministradorRepository {
    private List<Administrador> administradores;
    private final AtomicLong idGenerator = new AtomicLong(1);

    public AdministradorRepository() {
        this.administradores = new ArrayList<>();
    }

    @Override
    public void guardar(Administrador administrador) {
        if (administrador.getId() != null) {
            administrador.setId(idGenerator.getAndIncrement());
            this.administradores.add(administrador);
        }
    }

    @Override
    public void guardar(List<Administrador> listaAdministradores) {
        administradores.addAll(listaAdministradores);
    }

    @Override
    public List<Administrador> buscarATodos() {
        return this.administradores.stream().toList();
    }

    @Override
    public Administrador buscarID(Long id) {
        return administradores.stream()
                .filter(administrador -> Objects.equals(administrador.getId(), id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void actualizar(Administrador administradorActualizado) {
        for (int i = 0; i < administradores.size(); i++) {
            Administrador administradorExistente = administradores.get(i);
            if (Objects.equals(administradorExistente.getId(), administradorActualizado.getId())) {
                administradores.set(i, administradorActualizado);
                return;
            }
        }
        throw new NoSuchElementException("No se encontró un administrador con ID: " + administradorActualizado.getId());
    }

    @Override
    public Administrador buscarPorUsuario(Long idUsuario) {
        return administradores.stream()
                .filter(administrador -> Objects.equals(administrador.getUsuario().getId(), idUsuario))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Administrador buscarAlAzar() {
        if (administradores.isEmpty()) {
            return null;
        }
        Random random = new Random();
        int index = random.nextInt(administradores.size());
        return administradores.get(index);
    }
}