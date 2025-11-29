package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controlador REST para autenticar usuarios y emitir tokens JWT en la ruta
 * {@code /api/auth}.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    /** Gestor de autenticación de Spring Security */
    @Autowired
    private AuthenticationManager authenticationManager;

    /** Proveedor de tokens JWT */
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * Autentica un usuario y genera un token JWT.
     *
     * @param loginRequest credenciales con llaves {@code username} y {@code password}
     * @return token JWT o mensaje de error con el código HTTP correspondiente
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            Object principal = authentication.getPrincipal();
            if (!(principal instanceof UserDetails userDetails)) {
                return ResponseEntity.status(500).body(Map.of("error", "No se pudo cargar el usuario"));
            }
            String token = jwtTokenProvider.generateToken(userDetails);
            return ResponseEntity.ok(Map.of("token", token));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }
    }
}
