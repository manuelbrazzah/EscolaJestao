
package Jasmy.services;

import Jasmy.model.usuario;
import Jasmy.dto.LoginRequest;
import Jasmy.repositories.UsuarioRepository;
import Jasmy.security.JwtUtil;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

@Service
public class LoginService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, String> login(LoginRequest dados) {

        usuario utilizador = usuarioRepository
            .findByEmail(dados.getEmail())
            .orElseThrow(() ->
                new RuntimeException("Email ou senha incorrectos!")
            );

        if (!passwordEncoder.matches(
                dados.getSenha(),
                utilizador.getSenha())) {

            throw new RuntimeException("Email ou senha incorrectos!");
        }

        if (!"ACTIVO".equals(utilizador.getEstado())) {
            throw new RuntimeException(
                "A sua conta ainda não está activa!"
            );
        }

        if (utilizador.getPerfil() == null ||
                utilizador.getPerfil().isBlank()) {

            throw new RuntimeException(
                "A sua conta ainda não possui um perfil atribuído!"
            );
        }

        String token = jwtUtil.gerarToken(
            utilizador.getEmail(),
            utilizador.getPerfil()
        );

        return Map.of(
            "token", token,
            "perfil", utilizador.getPerfil()
        );
    }
}
