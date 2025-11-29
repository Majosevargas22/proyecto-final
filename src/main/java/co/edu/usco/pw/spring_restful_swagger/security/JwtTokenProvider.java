package co.edu.usco.pw.spring_restful_swagger.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * Proveedor de tokens JWT para la autenticación de la API REST. Genera, valida y
 * extrae información de los tokens usando el secreto y expiración configurados en
 * {@code application.properties}.
 *
 * Propiedades utilizadas:
 * <ul>
 *   <li>{@code app.jwt.secret}: clave Base64 para firmar tokens.</li>
 *   <li>{@code app.jwt.expiration-ms}: expiración en milisegundos (por defecto 3600000).</li>
 * </ul>
 */
@Component
public class JwtTokenProvider {

    /** Clave secreta para firmar los tokens JWT (codificada en Base64) */
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    /** Tiempo de expiración del token en milisegundos */
    @Value("${app.jwt.expiration-ms:3600000}")
    private long jwtExpirationInMs;

    /**
     * Obtiene la clave de firma a partir del secreto configurado.
     * 
     * @return la clave HMAC para firmar/verificar tokens
     */
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Genera un token JWT para el usuario especificado incluyendo subject, roles,
     * fecha de emisión y expiración.
     *
     * @param userDetails detalles del usuario autenticado
     * @return el token JWT generado como String
     */
    public String generateToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        String authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("roles", authorities)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extrae el nombre de usuario desde un token JWT.
     * 
     * @param token el token JWT del cual extraer el usuario
     * @return el nombre de usuario (subject) contenido en el token
     */
    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    /**
     * Valida un token JWT verificando su firma y expiración.
     * 
     * @param authToken el token JWT a validar
     * @return {@code true} si el token es válido, {@code false} en caso contrario
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
