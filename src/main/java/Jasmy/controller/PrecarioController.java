
package Jasmy.controller;

import Jasmy.model.precario;
import Jasmy.services.PrecarioService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/precarios")
@CrossOrigin(origins = "http://localhost:5173")
public class PrecarioController {

    private final PrecarioService precarioService;

    public PrecarioController(PrecarioService precarioService) {
        this.precarioService = precarioService;
    }

    // Registar preço
    @PostMapping
    public precario salvar(@RequestBody precario novoPrecario) {
        return precarioService.salvar(novoPrecario);
    }

    // Listar preços
    @GetMapping
    public List<precario> listarTodos() {
        return precarioService.listarTodos();
    }

    // Buscar preço por ID
    @GetMapping("/{id}")
    public precario buscarPorId(@PathVariable Long id) {
        return precarioService.buscarPorId(id);
    }

    // Actualizar preço
    @PutMapping("/{id}")
    public precario atualizar(
        @PathVariable Long id,
        @RequestBody precario dados
    ) {
        return precarioService.atualizar(id, dados);
    }

    // Eliminar preço
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        precarioService.eliminar(id);
    }
}
