package snp.sipeip.sipeip2.config;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import snp.sipeip.sipeip2.model.Usuario.Usuario;
import snp.sipeip.sipeip2.repository.Usuario.UsuarioRepository;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        return "/api/auth/login".equals(
                request.getServletPath())
                || "OPTIONS".equalsIgnoreCase(
                request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        String authHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null
                || !authHeader.startsWith("Bearer ")) {

            chain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            String correo = jwtUtil.extractCorreo(token);

            if (correo == null || correo.isBlank()) {
                responderNoAutorizado(response);
                return;
            }

            Usuario usuario =
                    usuarioRepository.findByCorreo(correo)
                            .orElse(null);

            if (usuario == null
                    || !usuario.isEnabled()
                    || usuario.getRol() == null
                    || usuario.getRol().getNombre() == null
                    || usuario.getRol().getNombre().isBlank()) {

                responderNoAutorizado(response);
                return;
            }

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            usuario,
                            null,
                            usuario.getAuthorities()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request));

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException e) {

            responderNoAutorizado(response);
            return;
        }

        chain.doFilter(request, response);
    }

    private void responderNoAutorizado(
            HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(
                HttpServletResponse.SC_UNAUTHORIZED);

        response.setContentType(
                "application/json;charset=UTF-8");

        response.getWriter().write(
                "{\"mensaje\":\"Sesión inválida o expirada\"}");
    }
}