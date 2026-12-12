
package Jasmy.controller;

import Jasmy.dto.UsuarioResponse;
import Jasmy.model.usuario;
import Jasmy.services.UsuarioService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // LISTAR TODOS
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {

        List<UsuarioResponse> utilizadores =
            usuarioService.listarTodos()
                .stream()
                .map(UsuarioResponse::new)
                .toList();

        return ResponseEntity.ok(utilizadores);
    }

    // LISTAR PENDENTES
    @GetMapping("/pendentes")
    public ResponseEntity<List<UsuarioResponse>> listarPendentes() {

        List<UsuarioResponse> utilizadores =
            usuarioService.listarPendentes()
                .stream()
                .map(UsuarioResponse::new)
                .toList();

        return ResponseEntity.ok(utilizadores);
    }

    // APROVAR UTILIZADOR
    @PutMapping("/{id}/aprovar")
    public ResponseEntity<UsuarioResponse> aprovar(
            @PathVariable Long id,
            @RequestBody Map<String, String> dados) {

        usuario utilizador = usuarioService.aprovar(
            id,
            dados.get("perfil")
        );

        return ResponseEntity.ok(
            new UsuarioResponse(utilizador)
        );
    }

    // BLOQUEAR UTILIZADOR
    @PutMapping("/{id}/bloquear")
    public ResponseEntity<UsuarioResponse> bloquear(
            @PathVariable Long id) {

        usuario utilizador = usuarioService.bloquear(id);

        return ResponseEntity.ok(
            new UsuarioResponse(utilizador)
        );
    }

    // REACTIVAR UTILIZADOR
    @PutMapping("/{id}/reactivar")
    public ResponseEntity<UsuarioResponse> reactivar(
            @PathVariable Long id) {

        usuario utilizador = usuarioService.reactivar(id);

        return ResponseEntity.ok(
            new UsuarioResponse(utilizador)
        );
    }
}
