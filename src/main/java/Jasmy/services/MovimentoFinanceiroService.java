
package Jasmy.services;

import Jasmy.model.movimento_financeiro;
import Jasmy.model.conta_financeira;
import Jasmy.repositories.MovimentoFinanceiroRepository;
import Jasmy.repositories.ContaFinanceiraRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MovimentoFinanceiroService {

    private final MovimentoFinanceiroRepository movimentoRepository;
    private final ContaFinanceiraRepository contaRepository;

    public MovimentoFinanceiroService(
            MovimentoFinanceiroRepository movimentoRepository,
            ContaFinanceiraRepository contaRepository) {
        this.movimentoRepository = movimentoRepository;
        this.contaRepository = contaRepository;
    }

    public List<movimento_financeiro> listarTodos() {
        return movimentoRepository.findAllByOrderByDataDescIdDesc();
    }

    public List<movimento_financeiro> listarPorTipo(String tipo) {
        return movimentoRepository.findByTipoOrderByDataDescIdDesc(
                tipo.toUpperCase()
        );
    }

    @Transactional
    public movimento_financeiro registar(movimento_financeiro movimento) {

        validarMovimento(movimento);

        // Evitar duplicar movimentos originados por pagamentos
        if (movimento.getOrigemPagamentoId() != null
                && movimentoRepository.existsByOrigemAndOrigemPagamentoId(
                        movimento.getOrigem(),
                        movimento.getOrigemPagamentoId())) {
            throw new RuntimeException(
                    "Este pagamento já possui um movimento financeiro registado."
            );
        }

        conta_financeira conta = contaRepository
                .findById(movimento.getContaFinanceiraId())
                .orElseThrow(() ->
                        new RuntimeException("Conta financeira não encontrada.")
                );

        if (!"ACTIVA".equalsIgnoreCase(conta.getEstado())) {
            throw new RuntimeException("Esta conta financeira está inactiva.");
        }

        BigDecimal valor = movimento.getValor();

        if ("ENTRADA".equals(movimento.getTipo())) {
            conta.setSaldoActual(conta.getSaldoActual().add(valor));

        } else {
            if (conta.getSaldoActual().compareTo(valor) < 0) {
                throw new RuntimeException(
                        "Saldo insuficiente na conta financeira."
                );
            }

            conta.setSaldoActual(conta.getSaldoActual().subtract(valor));
        }

        contaRepository.save(conta);

        return movimentoRepository.save(movimento);
    }

    @Transactional
    public void eliminar(Long id) {

        movimento_financeiro movimento = movimentoRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Movimento financeiro não encontrado.")
                );

        conta_financeira conta = contaRepository
                .findById(movimento.getContaFinanceiraId())
                .orElseThrow(() ->
                        new RuntimeException("Conta financeira não encontrada.")
                );

        BigDecimal valor = movimento.getValor();

        // Reverter o efeito do movimento no saldo
        if ("ENTRADA".equals(movimento.getTipo())) {
            conta.setSaldoActual(conta.getSaldoActual().subtract(valor));
        } else {
            conta.setSaldoActual(conta.getSaldoActual().add(valor));
        }

        contaRepository.save(conta);
        movimentoRepository.delete(movimento);
    }

    private void validarMovimento(movimento_financeiro movimento) {

        if (movimento.getTipo() == null ||
                (!movimento.getTipo().equalsIgnoreCase("ENTRADA")
                && !movimento.getTipo().equalsIgnoreCase("SAIDA"))) {
            throw new RuntimeException("Tipo de movimento inválido.");
        }

        movimento.setTipo(movimento.getTipo().toUpperCase());

        if (movimento.getCategoria() == null ||
                movimento.getCategoria().isBlank()) {
            throw new RuntimeException("A categoria é obrigatória.");
        }

        if (movimento.getDescricao() == null ||
                movimento.getDescricao().isBlank()) {
            throw new RuntimeException("A descrição é obrigatória.");
        }

        if (movimento.getTipoAssociacao() == null ||
                movimento.getTipoAssociacao().isBlank()) {
            throw new RuntimeException("A associação é obrigatória.");
        }

        if (movimento.getAssociacao() == null ||
                movimento.getAssociacao().isBlank()) {
            throw new RuntimeException("A identificação da associação é obrigatória.");
        }

        if (movimento.getValor() == null ||
                movimento.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("O valor deve ser superior a zero.");
        }

        if (movimento.getContaFinanceiraId() == null) {
            throw new RuntimeException("A conta financeira é obrigatória.");
        }

        if (movimento.getData() == null) {
            throw new RuntimeException("A data do movimento é obrigatória.");
        }
    }
}
