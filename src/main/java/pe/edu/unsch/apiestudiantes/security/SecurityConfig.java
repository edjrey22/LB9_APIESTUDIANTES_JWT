package pe.edu.unsch.apiestudiantes.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración central de seguridad:
 *  - API sin estado (STATELESS): no hay sesión, cada petición trae su JWT.
 *  - Rutas públicas: login/registro, Swagger y consola H2.
 *  - GET de estudiantes: cualquier usuario autenticado (USER o ADMIN).
 *  - POST / PUT / DELETE de estudiantes: solo ADMIN.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ESTUDIANTES = "/api/v1/estudiantes/**";

    private final JwtAuthenticationFilter jwtFilter;
    private final SecurityErrorHandlers errorHandlers;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, SecurityErrorHandlers errorHandlers) {
        this.jwtFilter = jwtFilter;
        this.errorHandlers = errorHandlers;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF no aplica: la API no usa cookies de sesión, usa tokens
            .csrf(csrf -> csrf.disable())
            // Permitir que la consola H2 se muestre en un iframe
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))
            // Sin sesiones en el servidor
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/error").permitAll()
                // Autorización por roles
                .requestMatchers(HttpMethod.GET, ESTUDIANTES).hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/v1/estudiantes").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, ESTUDIANTES).hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, ESTUDIANTES).hasRole("ADMIN")
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated())
            // Respuestas JSON para 401 y 403
            .exceptionHandling(e -> e
                .authenticationEntryPoint(errorHandlers.entryPoint())
                .accessDeniedHandler(errorHandlers.accessDeniedHandler()))
            // Nuestro filtro JWT se ejecuta antes del filtro de usuario/contraseña
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** Cifrado de contraseñas con BCrypt (hash + salt). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Administrador de autenticación que usa UsuarioDetailsService + BCrypt. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
