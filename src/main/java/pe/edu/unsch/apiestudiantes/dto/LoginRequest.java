package pe.edu.unsch.apiestudiantes.dto;

import jakarta.validation.constraints.NotBlank;

/** Datos que envía el cliente para iniciar sesión. */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio") String username,
        @NotBlank(message = "La contraseña es obligatoria") String password
) {
}
