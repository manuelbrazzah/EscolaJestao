
package Jasmy.controller;

import Jasmy.model.matricula;
import Jasmy.services.MatriculaService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matriculas")
@CrossOrigin(origins = "http://localhost:5173")

public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    // MATRICULA INDIVIDUAL
    @PostMapping
    public matricula salvar(@RequestBody matricula dados) {
        return matriculaService.salvar(dados);
    }

    // MATRICULA EM LOTE
    @PostMapping("/lote")
    public Map<String, Object> salvarEmLote(
        @RequestBody List<matricula> lista
    ) {
        return matriculaService.salvarEmLote(lista);
    }

    @GetMapping
    public List<matricula> listarTodos() {
        return matriculaService.listarTodos();
    }

    @GetMapping("/{id}")
    public matricula buscarPorId(@PathVariable Long id) {
        return matriculaService.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        matriculaService.eliminar(id);
    }
}
