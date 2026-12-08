
package Jasmy.controller;

import Jasmy.model.aluno;
import Jasmy.services.AlunoService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/alunos")
@CrossOrigin(origins = "http://localhost:5173")

public class AlunoController {

    private final AlunoService alunoService;

    public AlunoController(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    // Listar alunos
    @GetMapping
    public ResponseEntity<List<aluno>> listarTodos() {
        return ResponseEntity.ok(alunoService.listarTodos());
    }

    // Registar aluno
    @PostMapping
    public ResponseEntity<aluno> salvar(@RequestBody aluno aluno) {
        aluno novoAluno = alunoService.salvar(aluno);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(novoAluno);
    }

    // Atualizar aluno
    @PutMapping("/{id}")
    public ResponseEntity<aluno> atualizar(
            @PathVariable Long id,
            @RequestBody aluno dadosAluno) {

        aluno alunoAtualizado = alunoService.atualizar(id, dadosAluno);

        return ResponseEntity.ok(alunoAtualizado);
    }

    // Eliminar aluno
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        alunoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
