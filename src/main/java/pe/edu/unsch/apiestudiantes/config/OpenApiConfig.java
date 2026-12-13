package pe.edu.unsch.apiestudiantes.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Agrega a Swagger UI el esquema de seguridad "bearerAuth" (JWT),
 * lo que habilita el botón "Authorize" para pegar el token.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API REST - Gestión de Estudiantes",
        version = "1.0",
        description = "IS488 Arquitectura de Software - UNSCH. API protegida con JWT."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Pegue aquí el token obtenido en /api/v1/auth/login")
public class OpenApiConfig {
}
