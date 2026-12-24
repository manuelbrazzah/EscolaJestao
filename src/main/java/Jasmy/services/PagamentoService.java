package Jasmy.services;

import Jasmy.model.pagamento;
import Jasmy.model.obrigacao_financeira;
import Jasmy.repositories.PagamentoRepository;
import Jasmy.repositories.ObrigacaoFinanceiraRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final ObrigacaoFinanceiraRepository obrigacaoRepository;

    public PagamentoService(
            PagamentoRepository pagamentoRepository,
            ObrigacaoFinanceiraRepository obrigacaoRepository) {

        this.pagamentoRepository = pagamentoRepository;
        this.obrigacaoRepository = obrigacaoRepository;
    }

    public List<pagamento> listarTodos() {
        return pagamentoRepository.findAll();
    }

    public List<pagamento> listarPorObrigacao(Long obrigacaoId) {
        return pagamentoRepository.findByObrigacaoId(obrigacaoId);
    }

    public pagamento buscarPorId(Long id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pagamento nao encontrado."));
    }

    @Transactional
    public pagamento registarPagamento(pagamento dados) {

        if (dados.getObrigacao() == null ||
                dados.getObrigacao().getId() == null) {
            throw new RuntimeException("A obrigacao e obrigatoria.");
        }

        obrigacao_financeira obrigacao = obrigacaoRepository
                .findById(dados.getObrigacao().getId())
                .orElseThrow(() ->
                        new RuntimeException("Obrigacao nao encontrada."));

        if (dados.getValor() == null ||
                dados.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("O valor deve ser maior que zero.");
        }

        if (dados.getValor().compareTo(obrigacao.getValorPendente()) > 0) {
            throw new RuntimeException(
                    "O pagamento nao pode ser superior a divida pendente.");
        }

        if (dados.getData() == null) {
            dados.setData(LocalDate.now());
        }

        if (dados.getMetodo() == null ||
                dados.getMetodo().isBlank()) {
            throw new RuntimeException("O metodo de pagamento e obrigatorio.");
        }

        BigDecimal novoValorPago = obrigacao.getValorPago()
                .add(dados.getValor());

        BigDecimal novoValorPendente = obrigacao.getValorFinal()
                .subtract(novoValorPago);

        obrigacao.setValorPago(novoValorPago);
        obrigacao.setValorPendente(novoValorPendente);

        if (novoValorPendente.compareTo(BigDecimal.ZERO) == 0) {
            obrigacao.setEstado("PAGO");
        } else if (novoValorPago.compareTo(BigDecimal.ZERO) > 0) {
            obrigacao.setEstado("PARCIAL");
        } else if (obrigacao.getDataVencimento() != null &&
                obrigacao.getDataVencimento().isBefore(LocalDate.now())) {
            obrigacao.setEstado("ATRASADO");
        } else {
            obrigacao.setEstado("PENDENTE");
        }

        dados.setObrigacao(obrigacao);

        obrigacaoRepository.save(obrigacao);

        return pagamentoRepository.save(dados);
    }

    public void eliminarPagamento(Long id) {
        throw new RuntimeException(
                "Os pagamentos nao podem ser eliminados directamente. E necessario efectuar um estorno.");
    }
}