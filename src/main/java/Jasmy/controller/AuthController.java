package Jasmy.controller;

import Jasmy.dto.RegistroRequest;
import Jasmy.services.UsuarioService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registar(
            @Valid @RequestBody RegistroRequest dados) {

        usuarioService.registar(dados);

        return ResponseEntity.ok(
                "Conta criada com sucesso! Aguarde a aprovação do administrador."
        );
    }
}