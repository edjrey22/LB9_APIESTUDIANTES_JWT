package pe.edu.unsch.apiestudiantes.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pe.edu.unsch.apiestudiantes.dto.AuthResponse;
import pe.edu.unsch.apiestudiantes.dto.LoginRequest;
import pe.edu.unsch.apiestudiantes.dto.RegisterRequest;
import pe.edu.unsch.apiestudiantes.model.Rol;
import pe.edu.unsch.apiestudiantes.model.Usuario;
import pe.edu.unsch.apiestudiantes.repository.UsuarioRepository;
import pe.edu.unsch.apiestudiantes.security.JwtService;

/**
 * Lógica de autenticación: registro de cuentas y login con emisión de JWT.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Registra una cuenta nueva con rol USER y contraseña cifrada con BCrypt. */
    public AuthResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("El usuario '" + request.username() + "' ya existe");
        }
        Usuario usuario = new Usuario(
                request.username(),
                passwordEncoder.encode(request.password()),
                Rol.USER);
        usuarioRepository.save(usuario);
        return construirRespuesta(usuario);
    }

    /** Verifica usuario y contraseña; si son correctos devuelve un token JWT. */
    public AuthResponse login(LoginRequest request) {
        // Lanza BadCredentialsException (401) si las credenciales no coinciden
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        Usuario usuario = (Usuario) auth.getPrincipal();
        return construirRespuesta(usuario);
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        String token = jwtService.generarToken(usuario);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpiracionMs() / 1000,
                usuario.getUsername(),
                usuario.getRol().name());
    }
}
