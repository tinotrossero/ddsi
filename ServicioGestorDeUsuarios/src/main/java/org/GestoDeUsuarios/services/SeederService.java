package org.GestoDeUsuarios.services;

import org.GestoDeUsuarios.models.entities.Permiso;
import org.GestoDeUsuarios.models.entities.Rol;
import org.GestoDeUsuarios.models.entities.Usuario;
import org.GestoDeUsuarios.models.repository.IRolRepository;
import org.GestoDeUsuarios.models.repository.IUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SeederService implements CommandLineRunner {

    @Autowired
    private IRolRepository rolRepository;

    @Autowired
    private IUsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        initRoles();
        initUsuarios();
    }

    private void initRoles() {
        // Verificar si ya existen roles
        if (rolRepository.count() > 0) {
            System.out.println(">>> SEEDER: Los roles ya están inicializados");
            return;
        }

        System.out.println(">>> SEEDER: Inicializando roles...");

        // Crear rol CONTRIBUYENTE
        Rol contribuyente = new Rol();
        contribuyente.setNombre("CONTRIBUYENTE");
        contribuyente.agregarPermiso(Permiso.CREAR_HECHO);
        contribuyente.agregarPermiso(Permiso.EDITAR_HECHO);
        contribuyente.agregarPermiso(Permiso.ELIMINAR_HECHO);

        // Crear rol ADMIN con todos los permisos
        Rol admin = new Rol();
        admin.setNombre("ADMIN");
        admin.agregarPermiso(Permiso.CREAR_HECHO);
        admin.agregarPermiso(Permiso.EDITAR_HECHO);
        admin.agregarPermiso(Permiso.ELIMINAR_HECHO);
        admin.agregarPermiso(Permiso.APROBAR_HECHO);
        admin.agregarPermiso(Permiso.CREAR_COLECCION);
        admin.agregarPermiso(Permiso.CARGAR_FUENTE_ESTATICA);
        admin.agregarPermiso(Permiso.CREAR_ADMIN);

        // Guardar roles
        rolRepository.save(contribuyente);
        rolRepository.save(admin);

        System.out.println(">>> SEEDER: Roles inicializados exitosamente");
        System.out.println("  - CONTRIBUYENTE: CREAR_HECHO, EDITAR_HECHO, ELIMINAR_HECHO");
        System.out.println("  - ADMIN: Todos los permisos");
    }

    private void initUsuarios() {
        // Verificar si ya existen usuarios
        if (usuarioRepository.count() > 0) {
            System.out.println(">>> SEEDER: Los usuarios ya están inicializados");
            return;
        }

        System.out.println(">>> SEEDER: Inicializando usuarios...");

        // Obtener roles
        Rol rolContribuyente = rolRepository.findByNombre("CONTRIBUYENTE")
                .orElseThrow(() -> new RuntimeException("Rol CONTRIBUYENTE no encontrado"));
        Rol rolAdmin = rolRepository.findByNombre("ADMIN")
                .orElseThrow(() -> new RuntimeException("Rol ADMIN no encontrado"));

        // Crear usuario admin
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setApellido("Sistema");
        admin.setNombreDeUsuario("admin");
        admin.setContrasenia(passwordEncoder.encode("admin123"));
        admin.setRol(rolAdmin);

//        // Crear usuario admin
//        Usuario admin2 = new Usuario();
//        admin2.setNombre("Administrador 2");
//        admin2.setApellido("Sistema_2");
//        admin2.setNombreDeUsuario("admin_2");
//        admin2.setContrasenia(passwordEncoder.encode("admin123"));
//        admin2.setRol(rolAdmin);

        // Crear primer contribuyente
        Usuario contrib1 = new Usuario();
        contrib1.setNombre("Juan");
        contrib1.setApellido("Pérez");
        contrib1.setNombreDeUsuario("juan");
        contrib1.setContrasenia(passwordEncoder.encode("juan123"));
        contrib1.setRol(rolContribuyente);

        // Crear segundo contribuyente
        Usuario contrib2 = new Usuario();
        contrib2.setNombre("María");
        contrib2.setApellido("García");
        contrib2.setNombreDeUsuario("maria");
        contrib2.setContrasenia(passwordEncoder.encode("maria123"));
        contrib2.setRol(rolContribuyente);

        // Guardar usuarios
        usuarioRepository.save(admin);
        //usuarioRepository.save(admin2);
        usuarioRepository.save(contrib1);
        usuarioRepository.save(contrib2);

        System.out.println(">>> SEEDER: Usuarios inicializados exitosamente");
    }
}