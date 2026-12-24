
package Jasmy.services;

import Jasmy.model.obrigacao_financeira;
import Jasmy.repositories.ObrigacaoFinanceiraRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ObrigacaoFinanceiraService {

    private final ObrigacaoFinanceiraRepository repository;

    public ObrigacaoFinanceiraService(
            ObrigacaoFinanceiraRepository repository) {
        this.repository = repository;
    }

    public List<obrigacao_financeira> listarTodas() {
        return repository.findAll();
    }

    public obrigacao_financeira buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Obrigação financeira não encontrada."));
    }

    public List<obrigacao_financeira> listarPorAluno(Long alunoId) {
        return repository.findByAlunoId(alunoId);
    }

    public List<obrigacao_financeira> listarPorTrabalhador(Long trabalhadorId) {
        return repository.findByTrabalhadorId(trabalhadorId);
    }

    public List<obrigacao_financeira> listarPorEstado(String estado) {
        return repository.findByEstado(estado);
    }

    public obrigacao_financeira criar(obrigacao_financeira dados) {

        validar(dados);

        if (dados.getAlunoId() != null &&
            repository.existsByOrigemIdAndOrigemTipoAndAlunoIdAndCategoria(
                dados.getOrigemId(),
                dados.getOrigemTipo(),
                dados.getAlunoId(),
                dados.getCategoria())) {

            throw new RuntimeException(
                "Esta obrigação já foi registada para este aluno e categoria.");
        }

        BigDecimal valorFinal =
                dados.getValorOriginal().subtract(dados.getDesconto());

        dados.setValorFinal(valorFinal);
        dados.setValorPago(BigDecimal.ZERO);
        dados.setValorPendente(valorFinal);

        atualizarEstado(dados);

        return repository.save(dados);
    }

    public obrigacao_financeira atualizar(
            Long id,
            obrigacao_financeira dados) {

        obrigacao_financeira existente = buscarPorId(id);

        validar(dados);

        BigDecimal valorFinal =
                dados.getValorOriginal().subtract(dados.getDesconto());

        if (valorFinal.compareTo(existente.getValorPago()) < 0) {
            throw new RuntimeException(
                "O valor final não pode ser inferior ao valor já pago.");
        }

        existente.setDescricao(dados.getDescricao());
        existente.setCategoria(dados.getCategoria());
        existente.setValorOriginal(dados.getValorOriginal());
        existente.setDesconto(dados.getDesconto());
        existente.setValorFinal(valorFinal);
        existente.setValorPendente(
                valorFinal.subtract(existente.getValorPago()));

        existente.setDataVencimento(dados.getDataVencimento());
        existente.setObservacao(dados.getObservacao());

        atualizarEstado(existente);

        return repository.save(existente);
    }

    public void eliminar(Long id) {

        obrigacao_financeira obrigacao = buscarPorId(id);

        if (obrigacao.getValorPago().compareTo(BigDecimal.ZERO) > 0) {
            throw new RuntimeException(
                "Não é possível eliminar uma obrigação que já possui pagamentos.");
        }

        repository.delete(obrigacao);
    }

    private void validar(obrigacao_financeira dados) {

        if (dados.getDescricao() == null ||
            dados.getDescricao().isBlank()) {

            throw new RuntimeException(
                "A descrição é obrigatória.");
        }

        if (dados.getCategoria() == null ||
            dados.getCategoria().isBlank()) {

            throw new RuntimeException(
                "A categoria é obrigatória.");
        }

        if (dados.getOrigemTipo() == null ||
            dados.getOrigemTipo().isBlank() ||
            dados.getOrigemId() == null) {

            throw new RuntimeException(
                "A origem da obrigação é obrigatória.");
        }

        if (dados.getAlunoId() == null &&
            dados.getTrabalhadorId() == null) {

            throw new RuntimeException(
                "A obrigação deve estar associada a um aluno ou trabalhador.");
        }

        if (dados.getValorOriginal() == null ||
            dados.getValorOriginal().compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                "O valor original deve ser positivo.");
        }

        if (dados.getDesconto() == null ||
            dados.getDesconto().compareTo(BigDecimal.ZERO) < 0 ||
            dados.getDesconto().compareTo(dados.getValorOriginal()) > 0) {

            throw new RuntimeException(
                "O desconto é inválido.");
        }
    }

    private void atualizarEstado(obrigacao_financeira obrigacao) {

        if (obrigacao.getValorPendente()
                .compareTo(BigDecimal.ZERO) <= 0) {

            obrigacao.setEstado("PAGO");

        } else if (obrigacao.getDataVencimento() != null &&
                obrigacao.getDataVencimento()
                    .isBefore(LocalDate.now())) {

            obrigacao.setEstado("ATRASADO");

        } else if (obrigacao.getValorPago()
                .compareTo(BigDecimal.ZERO) > 0) {

            obrigacao.setEstado("PARCIAL");

        } else {

            obrigacao.setEstado("PENDENTE");
        }
    }
}
