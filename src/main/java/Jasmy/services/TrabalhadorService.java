package Jasmy.services;

import Jasmy.model.trabalhador;
import Jasmy.repositories.TrabalhadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TrabalhadorService {

    private final TrabalhadorRepository trabalhadorRepository;

    public TrabalhadorService(TrabalhadorRepository trabalhadorRepository) {
        this.trabalhadorRepository = trabalhadorRepository;
    }

    // Registar trabalhador
    @Transactional
    public trabalhador salvar(trabalhador dados) {

        if (dados.getNumeroFuncionario() == null ||
            dados.getNumeroFuncionario().isBlank()) {
            throw new RuntimeException("O número do funcionário é obrigatório.");
        }

        if (trabalhadorRepository.existsByNumeroFuncionario(
                dados.getNumeroFuncionario())) {
            throw new RuntimeException("Este número de funcionário já está registado.");
        }

        prepararDados(dados);

        return trabalhadorRepository.save(dados);
    }

    // Listar todos os trabalhadores
    public List<trabalhador> listarTodos() {
        return trabalhadorRepository.findAll();
    }

    // Buscar trabalhador por ID
    public trabalhador buscarPorId(Long id) {
        return trabalhadorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Trabalhador não encontrado."));
    }

    // Actualizar trabalhador
    @Transactional
    public trabalhador atualizar(Long id, trabalhador dados) {

        trabalhador existente = buscarPorId(id);

        if (dados.getNumeroFuncionario() == null ||
            dados.getNumeroFuncionario().isBlank()) {
            throw new RuntimeException("O número do funcionário é obrigatório.");
        }

        if (trabalhadorRepository.existsByNumeroFuncionarioAndIdNot(
                dados.getNumeroFuncionario(), id)) {
            throw new RuntimeException("Este número de funcionário já pertence a outro trabalhador.");
        }

        existente.setNumeroFuncionario(dados.getNumeroFuncionario());
        existente.setNomeCompleto(dados.getNomeCompleto());
        existente.setDataNascimento(dados.getDataNascimento());
        existente.setSexo(dados.getSexo());
        existente.setContacto(dados.getContacto());
        existente.setEmail(dados.getEmail());
        existente.setMorada(dados.getMorada());
        existente.setDocumentoIdentificacao(dados.getDocumentoIdentificacao());

        existente.setCargo(dados.getCargo());
        existente.setDepartamento(dados.getDepartamento());
        existente.setTipoVinculo(dados.getTipoVinculo());
        existente.setDataAdmissao(dados.getDataAdmissao());
        existente.setEstado(dados.getEstado());

        existente.setEspecialidade(dados.getEspecialidade());
        existente.setNivelEnsino(dados.getNivelEnsino());
        existente.setDisciplinas(dados.getDisciplinas());

        // Preservar os valores salariais se não forem enviados
        if (dados.getSalarioBase() != null) {
            existente.setSalarioBase(dados.getSalarioBase());
        }

        if (dados.getSubsidios() != null) {
            existente.setSubsidios(dados.getSubsidios());
        }

        if (dados.getDescontos() != null) {
            existente.setDescontos(dados.getDescontos());
        }

        prepararDados(existente);

        return trabalhadorRepository.save(existente);
    }

    // Actualizar salário
    @Transactional
    public trabalhador atualizarSalario(Long id, trabalhador dados) {

        trabalhador existente = buscarPorId(id);

        existente.setSalarioBase(
                valorOuZero(dados.getSalarioBase())
        );

        existente.setSubsidios(
                valorOuZero(dados.getSubsidios())
        );

        existente.setDescontos(
                valorOuZero(dados.getDescontos())
        );

        return trabalhadorRepository.save(existente);
    }

    // Alternar estado entre Activo e Inactivo
    @Transactional
    public trabalhador alterarEstado(Long id) {

        trabalhador existente = buscarPorId(id);

        existente.setEstado(
                "Activo".equalsIgnoreCase(existente.getEstado())
                        ? "Inactivo"
                        : "Activo"
        );

        return trabalhadorRepository.save(existente);
    }

    // Eliminar trabalhador
    @Transactional
    public void eliminar(Long id) {

        trabalhador existente = buscarPorId(id);

        trabalhadorRepository.delete(existente);
    }

    private void prepararDados(trabalhador dados) {

        if (dados.getSalarioBase() == null) {
            dados.setSalarioBase(BigDecimal.ZERO);
        }

        if (dados.getSubsidios() == null) {
            dados.setSubsidios(BigDecimal.ZERO);
        }

        if (dados.getDescontos() == null) {
            dados.setDescontos(BigDecimal.ZERO);
        }

        if (dados.getEstado() == null || dados.getEstado().isBlank()) {
            dados.setEstado("Activo");
        }
    }

    private BigDecimal valorOuZero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}