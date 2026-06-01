package com.minimarket.config;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/**
 * Inicializa datos de prueba al arrancar la aplicacion (base de datos H2 en memoria):
 *  - Los tres roles del dominio: ROLE_CLIENTE, ROLE_EMPLEADO, ROLE_GERENTE.
 *  - Un usuario de ejemplo por cada rol, con la contrasena cifrada con BCrypt.
 *
 * Reemplaza al data.sql planteado en la semana 1: al cifrar en tiempo de ejecucion
 * se garantiza que el hash siempre corresponde a la contrasena conocida (password123).
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(RolRepository rolRepository,
                                      UsuarioRepository usuarioRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            Rol gerente = obtenerOCrearRol(rolRepository, "ROLE_GERENTE");
            Rol empleado = obtenerOCrearRol(rolRepository, "ROLE_EMPLEADO");
            Rol cliente = obtenerOCrearRol(rolRepository, "ROLE_CLIENTE");

            crearUsuarioSiNoExiste(usuarioRepository, passwordEncoder,
                    "gerente", "password123", Set.of(gerente));
            crearUsuarioSiNoExiste(usuarioRepository, passwordEncoder,
                    "empleado1", "password123", Set.of(empleado));
            crearUsuarioSiNoExiste(usuarioRepository, passwordEncoder,
                    "cliente1", "password123", Set.of(cliente));
        };
    }

    private Rol obtenerOCrearRol(RolRepository rolRepository, String nombre) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            return rolRepository.save(rol);
        });
    }

    private void crearUsuarioSiNoExiste(UsuarioRepository usuarioRepository,
                                        PasswordEncoder passwordEncoder,
                                        String username, String password, Set<Rol> roles) {
        if (usuarioRepository.findByUsername(username).isEmpty()) {
            Usuario usuario = new Usuario();
            usuario.setUsername(username);
            usuario.setPassword(passwordEncoder.encode(password));
            usuario.setRoles(roles);
            usuarioRepository.save(usuario);
        }
    }
}
