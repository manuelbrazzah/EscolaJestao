package Jasmy.services;

import Jasmy.model.conta_financeira;
import Jasmy.repositories.ContaFinanceiraRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContaFinanceiraService {

    private final ContaFinanceiraRepository repository;

    public ContaFinanceiraService(ContaFinanceiraRepository repository) {
        this.repository = repository;
    }

    public List<conta_financeira> listarTodas() {
        return repository.findAll();
    }

    public Optional<conta_financeira> buscarPorId(Long id) {
        return repository.findById(id);
    }


public List<conta_financeira> listarActivas() {
    return repository.findByEstadoIgnoreCaseOrderByNomeAsc("ACTIVA");
}


    public conta_financeira salvar(conta_financeira conta) {
        return repository.save(conta);
    }

    

    public conta_financeira atualizar(Long id, conta_financeira dados) {
        conta_financeira conta = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Conta financeira não encontrada."));

        conta.setNome(dados.getNome());
        conta.setTipo(dados.getTipo());
        conta.setBanco(dados.getBanco());
        conta.setNumeroConta(dados.getNumeroConta());
        conta.setSaldoInicial(dados.getSaldoInicial());
        conta.setDescricao(dados.getDescricao());
        conta.setEstado(dados.getEstado());

        return repository.save(conta);
    }

    public void eliminar(Long id) {
        conta_financeira conta = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Conta financeira não encontrada."));

        repository.delete(conta);
    }
}