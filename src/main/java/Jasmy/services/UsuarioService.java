package Jasmy.services;

import Jasmy.model.usuario;
import Jasmy.dto.RegistroRequest;
import Jasmy.repositories.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public usuario registar(RegistroRequest dados) {

        if (usuarioRepository.findByEmail(dados.getEmail()).isPresent()) {
            throw new RuntimeException("Este email já está registado!");
        }

        usuario novoUsuario = new usuario();

        novoUsuario.setNomeCompleto(dados.getNomeCompleto());
        novoUsuario.setEmail(dados.getEmail());

        novoUsuario.setSenha(
                passwordEncoder.encode(dados.getSenha())
        );

        novoUsuario.setPerfil(null);
        novoUsuario.setEstado("PENDENTE");

        return usuarioRepository.save(novoUsuario);
    }
}