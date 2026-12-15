package Jasmy.controller;

import Jasmy.model.trabalhador;
import Jasmy.services.TrabalhadorService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/trabalhadores")
@CrossOrigin(origins = "http://localhost:5173")
public class TrabalhadorController {

    private final TrabalhadorService trabalhadorService;

    public TrabalhadorController(TrabalhadorService trabalhadorService) {
        this.trabalhadorService = trabalhadorService;
    }

    // Listar todos
    @GetMapping
    public ResponseEntity<List<trabalhador>> listarTodos() {
        return ResponseEntity.ok(trabalhadorService.listarTodos());
    }

    // Buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<trabalhador> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(trabalhadorService.buscarPorId(id));
    }

    // Registar
    @PostMapping
    public ResponseEntity<trabalhador> salvar(
            @RequestBody trabalhador dados) {

        trabalhador novo = trabalhadorService.salvar(dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    // Actualizar
    @PutMapping("/{id}")
    public ResponseEntity<trabalhador> atualizar(
            @PathVariable Long id,
            @RequestBody trabalhador dados) {

        return ResponseEntity.ok(
                trabalhadorService.atualizar(id, dados)
        );
    }

    // Actualizar salário
    @PutMapping("/{id}/salario")
    public ResponseEntity<trabalhador> atualizarSalario(
            @PathVariable Long id,
            @RequestBody trabalhador dados) {

        return ResponseEntity.ok(
                trabalhadorService.atualizarSalario(id, dados)
        );
    }

    // Alterar estado
    @PatchMapping("/{id}/estado")
    public ResponseEntity<trabalhador> alterarEstado(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                trabalhadorService.alterarEstado(id)
        );
    }

    // Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        trabalhadorService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}