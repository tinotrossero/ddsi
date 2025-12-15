package org.GestoDeUsuarios.services;

import lombok.RequiredArgsConstructor;
import org.GestoDeUsuarios.models.repository.IUsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final IUsuarioRepository usuarioRepository;

    public List<Long> obtenerIdsDeAdmins() {
        return usuarioRepository.findAll().stream()
                .filter(usuario -> "ADMIN".equalsIgnoreCase(usuario.getRol().getNombre()))
                .map(usuario -> usuario.getId())
                .toList();
    }
}