
package Jasmy.controller;

import Jasmy.model.movimento_financeiro;
import Jasmy.services.MovimentoFinanceiroService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimentos-financeiros")
public class MovimentoFinanceiroController {

    private final MovimentoFinanceiroService service;

    public MovimentoFinanceiroController(
            MovimentoFinanceiroService service) {
        this.service = service;
    }

    // Listar todos os movimentos
    @GetMapping
    public ResponseEntity<List<movimento_financeiro>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    // Listar movimentos por tipo: ENTRADA ou SAIDA
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<?> listarPorTipo(@PathVariable String tipo) {
        try {
            return ResponseEntity.ok(service.listarPorTipo(tipo));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Registar movimento
    @PostMapping
    public ResponseEntity<?> registar(
            @RequestBody movimento_financeiro movimento) {
        try {
            movimento_financeiro salvo = service.registar(movimento);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(salvo);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Eliminar movimento
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            service.eliminar(id);

            return ResponseEntity.ok(
                    "Movimento financeiro eliminado com sucesso."
            );

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
}
