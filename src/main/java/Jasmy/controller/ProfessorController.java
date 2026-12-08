
package Jasmy.controller;

import Jasmy.model.professor;
import Jasmy.services.ProfessorService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/professores")
@CrossOrigin(origins = "http://localhost:5173")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    // Listar todos os professores
    @GetMapping
    public ResponseEntity<List<professor>> listarTodos() {
        return ResponseEntity.ok(professorService.listarTodos());
    }

    // Registar professor
    @PostMapping
    public ResponseEntity<professor> salvar(@RequestBody professor professor) {

        professor novoProfessor = professorService.salvar(professor);

        return ResponseEntity.status(HttpStatus.CREATED).body(novoProfessor);
    }

    // Actualizar professor
    @PutMapping("/{id}")
    public ResponseEntity<professor> atualizar(
            @PathVariable Long id,
            @RequestBody professor dadosProfessor) {

        professor professorAtualizado = professorService.atualizar(id, dadosProfessor);

        return ResponseEntity.ok(professorAtualizado);
    }

    // Eliminar professor
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        professorService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
