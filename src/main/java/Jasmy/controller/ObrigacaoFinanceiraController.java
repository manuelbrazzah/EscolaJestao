
package Jasmy.controller;

import Jasmy.model.obrigacao_financeira;
import Jasmy.services.ObrigacaoFinanceiraService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/obrigacoes-financeiras")
@CrossOrigin(origins = "http://localhost:5173")
public class ObrigacaoFinanceiraController {

    private final ObrigacaoFinanceiraService service;

    public ObrigacaoFinanceiraController(
            ObrigacaoFinanceiraService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<obrigacao_financeira>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<obrigacao_financeira> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<obrigacao_financeira>> listarPorAluno(
            @PathVariable Long alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }

    @GetMapping("/trabalhador/{trabalhadorId}")
    public ResponseEntity<List<obrigacao_financeira>> listarPorTrabalhador(
            @PathVariable Long trabalhadorId) {
        return ResponseEntity.ok(service.listarPorTrabalhador(trabalhadorId));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<obrigacao_financeira>> listarPorEstado(
            @PathVariable String estado) {
        return ResponseEntity.ok(service.listarPorEstado(estado.toUpperCase()));
    }

    @PostMapping
    public ResponseEntity<obrigacao_financeira> criar(
            @RequestBody obrigacao_financeira dados) {
        return ResponseEntity.ok(service.criar(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<obrigacao_financeira> atualizar(
            @PathVariable Long id,
            @RequestBody obrigacao_financeira dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
