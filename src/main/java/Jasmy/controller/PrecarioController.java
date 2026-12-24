



package Jasmy.controller;

import Jasmy.model.precario;
import Jasmy.services.PrecarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/precarios")
@CrossOrigin(origins = "http://localhost:5173")
public class PrecarioController {

    private final PrecarioService service;

    public PrecarioController(PrecarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<precario>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<precario>> listarActivos() {
        return ResponseEntity.ok(service.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<precario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<precario> criar(@RequestBody precario dados) {
        return ResponseEntity.ok(service.criar(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<precario> atualizar(
        @PathVariable Long id,
        @RequestBody precario dados
    ) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

