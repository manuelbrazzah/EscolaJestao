
package Jasmy.controller;

import Jasmy.model.conta_financeira;
import Jasmy.services.ContaFinanceiraService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contas-financeiras")
@CrossOrigin(origins = "http://localhost:5173")
public class ContaFinanceiraController {

    private final ContaFinanceiraService service;

    public ContaFinanceiraController(ContaFinanceiraService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<conta_financeira>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<conta_financeira>> listarActivas() {
        return ResponseEntity.ok(service.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<conta_financeira> buscarPorId(
        @PathVariable Long id
    ) {
        return service.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<conta_financeira> criar(
        @RequestBody conta_financeira conta
    ) {
        return ResponseEntity.ok(service.salvar(conta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<conta_financeira> atualizar(
        @PathVariable Long id,
        @RequestBody conta_financeira dados
    ) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
