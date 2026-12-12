
package Jasmy.security;

import io.jsonwebtoken.Claims;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;

import org.springframework.stereotype.Component;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String autorizacao = request.getHeader("Authorization");

        if (autorizacao != null && autorizacao.startsWith("Bearer ")) {

            String token = autorizacao.substring(7);

            if (jwtUtil.validarToken(token)) {

                Claims dados = jwtUtil.extrairDados(token);

                String email = dados.getSubject();
                String perfil = dados.get("perfil", String.class);

                if (perfil != null && !perfil.isBlank()) {

                    SimpleGrantedAuthority autoridade =
                        new SimpleGrantedAuthority("ROLE_" + perfil);

                    UsernamePasswordAuthenticationToken autenticacao =
                        new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.singletonList(autoridade)
                        );

                    SecurityContextHolder.getContext()
                        .setAuthentication(autenticacao);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
