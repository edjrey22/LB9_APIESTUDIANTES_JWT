package pe.edu.unsch.apiestudiantes.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Respuestas JSON para los errores de seguridad:
 *  - 401 Unauthorized: no se envió token o el token es inválido/expirado.
 *  - 403 Forbidden  : el token es válido pero el rol no tiene permiso.
 */
@Component
public class SecurityErrorHandlers {

    public AuthenticationEntryPoint entryPoint() {
        return (request, response, ex) -> {
            String mensaje = request.getAttribute("jwt_error") != null
                    ? "Token JWT inválido o expirado"
                    : "Se requiere autenticación. Envíe el encabezado Authorization: Bearer <token>";
            escribir(response, 401, "Unauthorized", mensaje, request.getRequestURI());
        };
    }

    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) -> escribir(response, 403, "Forbidden",
                "No tiene permisos para realizar esta operación (se requiere rol ADMIN)",
                request.getRequestURI());
    }

    private void escribir(HttpServletResponse response, int status, String error,
                          String mensaje, String ruta) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"timestamp":"%s","status":%d,"error":"%s","mensaje":"%s","ruta":"%s"}"""
                .formatted(LocalDateTime.now(), status, error, mensaje, ruta));
    }
}
