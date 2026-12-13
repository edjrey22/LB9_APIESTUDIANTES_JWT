package pe.edu.unsch.apiestudiantes.dto;

/** Respuesta del login/registro: contiene el token JWT emitido. */
public record AuthResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String username,
        String rol
) {
}
