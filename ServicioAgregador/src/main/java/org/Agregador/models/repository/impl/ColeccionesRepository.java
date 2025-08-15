package org.Agregador.models.repository.impl;


import org.Agregador.models.entities.Coleccion.Coleccion;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.TipoFuente;
import org.Agregador.models.repository.IColeccionesRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;


@Repository
public class ColeccionesRepository implements IColeccionesRepository {
    private final List<Coleccion> colecciones;
    private final AtomicLong idGenerator = new AtomicLong(1);
    public ColeccionesRepository(){
        this.colecciones = new ArrayList<>();
    }

    @Override
    public void guardar(Coleccion coleccion){
        coleccion.setId(idGenerator.getAndIncrement());
        coleccion.generarHandle(coleccion.getId());
//        if (existeHandle(coleccion.getHandle())) {
//            throw new IllegalArgumentException("El handle ya está en uso.");
//        }
        this.colecciones.add(coleccion);
    }

    public boolean existeHandle(String handle) {
        return colecciones.stream().anyMatch(c -> c.getHandle().equalsIgnoreCase(handle));
    }

    @Override
    public void borrar(Coleccion coleccion) {
        this.colecciones.remove(coleccion);
    }

    @Override
    public List<Coleccion> buscarATodos() {
        return this.colecciones;
    }

    @Override
    public Coleccion buscarID(Long id) {
        return colecciones.stream().filter(coleccion -> Objects.equals(coleccion.getId(), id))
                .findFirst()
                .orElse(null);
    }
    @Override
    public void actualizarColeccion(Coleccion coleccion) {
        for (int i = 0; i < colecciones.size(); i++) {
            if (Objects.equals(colecciones.get(i).getId(), coleccion.getId())) {
                colecciones.set(i, coleccion);
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró la colección con id: " + coleccion.getId());
    }

    @Override
    public Coleccion buscarPorHandle(String handle) {
        return colecciones.stream()
                .filter(c -> c.getHandle().equalsIgnoreCase(handle))
                .findFirst()
                .orElse(null);
    }




}
