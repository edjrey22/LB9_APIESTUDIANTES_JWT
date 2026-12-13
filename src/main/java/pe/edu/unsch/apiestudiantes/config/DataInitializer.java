package pe.edu.unsch.apiestudiantes.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.unsch.apiestudiantes.model.Rol;
import pe.edu.unsch.apiestudiantes.model.Usuario;
import pe.edu.unsch.apiestudiantes.repository.UsuarioRepository;

/**
 * Crea dos usuarios de prueba al iniciar (la base H2 está en memoria):
 *   admin   / admin123  -> rol ADMIN
 *   usuario / user123   -> rol USER
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner crearUsuarios(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (!repo.existsByUsername("admin")) {
                repo.save(new Usuario("admin", encoder.encode("admin123"), Rol.ADMIN));
            }
            if (!repo.existsByUsername("usuario")) {
                repo.save(new Usuario("usuario", encoder.encode("user123"), Rol.USER));
            }
        };
    }
}
