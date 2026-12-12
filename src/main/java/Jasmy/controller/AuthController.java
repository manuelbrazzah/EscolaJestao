package Jasmy.controller;

import Jasmy.dto.RegistroRequest;
import Jasmy.dto.LoginRequest;
import Jasmy.services.UsuarioService;
import Jasmy.services.LoginService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioService usuarioService;
    private final LoginService loginService;

    public AuthController(
            UsuarioService usuarioService,
            LoginService loginService) {

        this.usuarioService = usuarioService;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registar(
            @Valid @RequestBody RegistroRequest dados) {

        usuarioService.registar(dados);

        return ResponseEntity.ok(
            "Conta criada com sucesso! Aguarde a aprovação do administrador."
        );
    }

   @PostMapping("/login")
public ResponseEntity<Map<String, String>> login(
        @Valid @RequestBody LoginRequest dados) {

    return ResponseEntity.ok(
        loginService.login(dados)
    );
}
}