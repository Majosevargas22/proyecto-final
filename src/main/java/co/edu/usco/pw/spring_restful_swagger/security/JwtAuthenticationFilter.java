package co.edu.usco.pw.spring_restful_swagger.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro de autenticación JWT que intercepta cada petición HTTP y:
 * 1) extrae el token del header Authorization, 2) lo valida con
 * {@link JwtTokenProvider} y 3) establece la autenticación en el
 * {@link SecurityContextHolder}. Solo se aplica a rutas {@code /api/**}.
 *
 * @author Universidad Surcolombiana
 * @version 1.0
 * @see JwtTokenProvider
 * @see OncePerRequestFilter
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Proveedor de tokens JWT para validación y extracción de datos */
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /** Servicio para cargar los detalles del usuario desde la base de datos */
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Procesa cada petición HTTP para extraer y validar el token JWT, y si es
     * correcto establece la autenticación en el contexto de Spring Security.
     *
     * @param request la petición HTTP entrante
     * @param response la respuesta HTTP
     * @param filterChain la cadena de filtros para continuar el procesamiento
     * @throws ServletException si ocurre un error en el servlet
     * @throws IOException si ocurre un error de entrada/salida
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String jwt = getJwtFromRequest(request);

        if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
            String username = jwtTokenProvider.getUsernameFromJWT(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrae el token JWT del header Authorization (formato Bearer).
     *
     * @param request la petición HTTP de la cual extraer el token
     * @return el token JWT sin el prefijo "Bearer ", o {@code null} si no existe
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
