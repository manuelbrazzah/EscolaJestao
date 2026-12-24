package Jasmy.controller;

import Jasmy.model.pagamento;
import Jasmy.services.PagamentoService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
@CrossOrigin(origins = "http://localhost:5173")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @GetMapping
    public List<pagamento> listarTodos() {
        return pagamentoService.listarTodos();
    }

    @GetMapping("/{id}")
    public pagamento buscarPorId(@PathVariable Long id) {
        return pagamentoService.buscarPorId(id);
    }

    @GetMapping("/obrigacao/{obrigacaoId}")
    public List<pagamento> listarPorObrigacao(
            @PathVariable Long obrigacaoId) {
        return pagamentoService.listarPorObrigacao(obrigacaoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public pagamento registarPagamento(@RequestBody pagamento dados) {
        return pagamentoService.registarPagamento(dados);
    }

    @DeleteMapping("/{id}")
    public void eliminarPagamento(@PathVariable Long id) {
        pagamentoService.eliminarPagamento(id);
    }
}