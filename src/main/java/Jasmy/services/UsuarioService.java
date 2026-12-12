
package Jasmy.services;

import Jasmy.model.usuario;
import Jasmy.dto.RegistroRequest;
import Jasmy.repositories.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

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

    // REGISTAR UTILIZADOR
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

    // LISTAR TODOS OS UTILIZADORES
    public List<usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // LISTAR UTILIZADORES PENDENTES
    public List<usuario> listarPendentes() {
        return usuarioRepository.findByEstado("PENDENTE");
    }

    // APROVAR UTILIZADOR E ATRIBUIR PERFIL
    public usuario aprovar(Long id, String perfil) {

        usuario utilizador = usuarioRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Utilizador não encontrado!")
            );

        if (!"PENDENTE".equals(utilizador.getEstado())) {
            throw new RuntimeException(
                "Esta conta não está pendente de aprovação!"
            );
        }

        if (perfil == null || perfil.isBlank()) {
            throw new RuntimeException("O perfil é obrigatório!");
        }

        utilizador.setPerfil(perfil);
        utilizador.setEstado("ACTIVO");

        return usuarioRepository.save(utilizador);
    }

    // BLOQUEAR UTILIZADOR
    public usuario bloquear(Long id) {

        usuario utilizador = usuarioRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Utilizador não encontrado!")
            );

        utilizador.setEstado("BLOQUEADO");

        return usuarioRepository.save(utilizador);
    }

    // REACTIVAR UTILIZADOR
    public usuario reactivar(Long id) {

        usuario utilizador = usuarioRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Utilizador não encontrado!")
            );

        utilizador.setEstado("ACTIVO");

        return usuarioRepository.save(utilizador);
    }
}
