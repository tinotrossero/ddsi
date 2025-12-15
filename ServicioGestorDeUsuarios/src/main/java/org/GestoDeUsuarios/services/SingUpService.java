package org.GestoDeUsuarios.services;

import org.GestoDeUsuarios.dto.AuthResponseDTO;
import org.GestoDeUsuarios.dto.RegistroUsuarioDTO;
import org.GestoDeUsuarios.exceptions.NotFoundException;
import org.GestoDeUsuarios.models.entities.Rol;
import org.GestoDeUsuarios.models.entities.Usuario;
import org.GestoDeUsuarios.models.repository.IRolRepository;
import org.GestoDeUsuarios.models.repository.IUsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SingUpService {

    private final IUsuarioRepository usuarioRepository;
    private final IRolRepository rolRepository;
    private final LoginService loginService;
    private final BCryptPasswordEncoder passwordEncoder;

    public SingUpService(IUsuarioRepository usuarioRepository, IRolRepository rolRepository, LoginService loginService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.loginService = loginService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public boolean existeUsuario(String username) {
        return usuarioRepository.findByNombreDeUsuario(username).isPresent();
    }

    public AuthResponseDTO registrarUsuario(RegistroUsuarioDTO registroDTO) {
        // Validar campos requeridos
        validarDatosRegistro(registroDTO);

        // Verificar si el usuario ya existe
        if (existeUsuario(registroDTO.getUsername())) {
            throw new IllegalArgumentException("El usuario ya existe");
        }

        // Determinar el rol (por defecto CONTRIBUYENTE si no se especifica)
        String rolNombre = (registroDTO.getRole() != null && !registroDTO.getRole().trim().isEmpty())
                ? registroDTO.getRole().toUpperCase()
                : "CONTRIBUYENTE";

        // Validar que el rol existe
        if (!rolNombre.equals("ADMIN") && !rolNombre.equals("CONTRIBUYENTE")) {
            throw new IllegalArgumentException("Rol inválido. Debe ser ADMIN o CONTRIBUYENTE");
        }

        // Obtener el rol
        Rol rol = rolRepository.findByNombre(rolNombre)
                .orElseThrow(() -> new NotFoundException("Rol", rolNombre));

        // Crear nuevo usuario
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(registroDTO.getNombre());
        nuevoUsuario.setApellido(registroDTO.getApellido());
        nuevoUsuario.setFechaNacimiento(registroDTO.getFechaNacimiento());
        nuevoUsuario.setNombreDeUsuario(registroDTO.getUsername());
        nuevoUsuario.setContrasenia(passwordEncoder.encode(registroDTO.getPassword()));
        nuevoUsuario.setRol(rol);

        // Guardar usuario
        usuarioRepository.save(nuevoUsuario);

        // Generar tokens
        String accessToken = loginService.generarAccessToken(nuevoUsuario.getNombreDeUsuario());
        String refreshToken = loginService.generarRefreshToken(nuevoUsuario.getNombreDeUsuario());

        return AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(nuevoUsuario.getNombreDeUsuario())
                .role(nuevoUsuario.getRol().getNombre())
                .permissions(nuevoUsuario.getPermisos().stream().map(permiso -> permiso.toString()).toList())
                .build();
    }

    private void validarDatosRegistro(RegistroUsuarioDTO registroDTO) {
        if (registroDTO.getNombre() == null || registroDTO.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es requerido");
        }
        if (registroDTO.getApellido() == null || registroDTO.getApellido().trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es requerido");
        }
        if (registroDTO.getUsername() == null || registroDTO.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario es requerido");
        }
        if (registroDTO.getPassword() == null || registroDTO.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es requerida");
        }
    }
}
