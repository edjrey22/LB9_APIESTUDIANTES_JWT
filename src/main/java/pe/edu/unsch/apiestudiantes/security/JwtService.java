package pe.edu.unsch.apiestudiantes.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.edu.unsch.apiestudiantes.model.Usuario;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Servicio encargado de crear, firmar y validar los tokens JWT.
 * Algoritmo de firma: HMAC-SHA. JJWT elige HS256/HS384/HS512 según el
 * tamaño de la clave; con la clave configurada (50 bytes = 400 bits) firma con HS384.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${jwt.secret}") String secretoBase64,
                      @Value("${jwt.expiration-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
    }

    /** Genera un token con el usuario (sub), su rol y la fecha de expiración. */
    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("rol", usuario.getRol().name())
                .issuer("api-estudiantes-unsch")
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /** Extrae el nombre de usuario (claim "sub") del token. */
    public String extraerUsername(String token) {
        return obtenerClaims(token).getSubject();
    }

    /** El token es válido si la firma es correcta, no expiró y pertenece al usuario. */
    public boolean esTokenValido(String token, String username) {
        try {
            Claims claims = obtenerClaims(token);
            return claims.getSubject().equals(username)
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Verifica la firma y devuelve el contenido (payload) del token. */
    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpiracionMs() {
        return expiracionMs;
    }
}
