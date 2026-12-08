
package Jasmy.controller;

import Jasmy.model.curso;
import Jasmy.services.CursoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@CrossOrigin(origins = "http://localhost:5173")

public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    // Registar curso
    @PostMapping
    public curso salvar(@RequestBody curso novoCurso) {
        return cursoService.salvar(novoCurso);
    }

    // Listar todos os cursos
    @GetMapping
    public List<curso> listarTodos() {
        return cursoService.listarTodos();
    }

    // Buscar curso por ID
    @GetMapping("/{id}")
    public curso buscarPorId(@PathVariable Long id) {
        return cursoService.buscarPorId(id);
    }

    // Atualizar curso
    @PutMapping("/{id}")
    public curso atualizar(
            @PathVariable Long id,
            @RequestBody curso dados) {
        return cursoService.atualizar(id, dados);
    }

    // Eliminar curso
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        cursoService.eliminar(id);
    }
}
