


package Jasmy.services;

import Jasmy.model.precario;
import Jasmy.model.historico_precario;
import Jasmy.model.curso;
import Jasmy.repositories.PrecarioRepository;
import Jasmy.repositories.CursoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PrecarioService {

    private final PrecarioRepository repository;
    private final CursoRepository cursoRepository;

    public PrecarioService(
        PrecarioRepository repository,
        CursoRepository cursoRepository
    ) {
        this.repository = repository;
        this.cursoRepository = cursoRepository;
    }

    public List<precario> listarTodos() {
        return repository.findAllByOrderByNomeAsc();
    }

    public List<precario> listarActivos() {
        return repository.findByAtivoTrueOrderByNomeAsc();
    }

    public precario buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Serviço do precário não encontrado.")
            );
    }

    @Transactional
    public precario criar(precario dados) {
        validarDados(dados);

        dados.setId(null);
        dados.setCodigo(gerarCodigo());

        if (dados.getAtivo() == null) {
            dados.setAtivo(true);
        }

        prepararCurso(dados);
        dados.setHistorico(new ArrayList<>());

        return repository.save(dados);
    }

    @Transactional
    public precario atualizar(Long id, precario dados) {
        precario existente = buscarPorId(id);

        validarDados(dados);

        BigDecimal valorAnterior = existente.getValor();
        BigDecimal valorNovo = dados.getValor();

        existente.setNome(dados.getNome());
        existente.setCategoria(dados.getCategoria());
        existente.setDescricao(dados.getDescricao());
        existente.setNivelEnsino(dados.getNivelEnsino());
        existente.setAbrangencia(dados.getAbrangencia());
        existente.setClasse(dados.getClasse());
        existente.setValor(valorNovo);
        existente.setPeriodicidade(dados.getPeriodicidade());

        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }

        prepararCurso(dados);
        existente.setCurso(dados.getCurso());

        if (valorAnterior.compareTo(valorNovo) != 0) {
            historico_precario item = new historico_precario();
            item.setValorAnterior(valorAnterior);
            item.setValorNovo(valorNovo);
            existente.adicionarHistorico(item);
        }

        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        precario existente = buscarPorId(id);
        repository.delete(existente);
    }

    private void validarDados(precario dados) {
        if (dados == null) {
            throw new RuntimeException("Os dados são obrigatórios.");
        }

        if (dados.getNome() == null || dados.getNome().isBlank()) {
            throw new RuntimeException("O nome do serviço é obrigatório.");
        }

        if (dados.getCategoria() == null || dados.getCategoria().isBlank()) {
            throw new RuntimeException("A categoria é obrigatória.");
        }

        if (dados.getNivelEnsino() == null || dados.getNivelEnsino().isBlank()) {
            throw new RuntimeException("O nível de ensino é obrigatório.");
        }

        if (dados.getAbrangencia() == null || dados.getAbrangencia().isBlank()) {
            throw new RuntimeException("A abrangência é obrigatória.");
        }

        if (dados.getValor() == null ||
            dados.getValor().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("O valor não pode ser negativo.");
        }

        if (dados.getPeriodicidade() == null || dados.getPeriodicidade().isBlank()) {
            throw new RuntimeException("A periodicidade é obrigatória.");
        }

        String abrangencia = dados.getAbrangencia();

        if (!List.of("nivel", "classe", "curso", "classe_curso").contains(abrangencia)) {
            throw new RuntimeException("Abrangência inválida.");
        }

        if (("classe".equals(abrangencia) || "classe_curso".equals(abrangencia)) &&
            (dados.getClasse() == null || dados.getClasse().isBlank())) {
            throw new RuntimeException("A classe é obrigatória.");
        }

        if (("curso".equals(abrangencia) || "classe_curso".equals(abrangencia)) &&
            dados.getCurso() == null) {
            throw new RuntimeException("O curso é obrigatório.");
        }
    }

    private void prepararCurso(precario dados) {
        String abrangencia = dados.getAbrangencia();

        if ("curso".equals(abrangencia) || "classe_curso".equals(abrangencia)) {
            if (dados.getCurso() == null || dados.getCurso().getId() == null) {
                throw new RuntimeException("Seleccione um curso válido.");
            }

            curso cursoEncontrado = cursoRepository.findById(
                dados.getCurso().getId()
            ).orElseThrow(() ->
                new RuntimeException("Curso não encontrado.")
            );

            dados.setCurso(cursoEncontrado);
        } else {
            dados.setCurso(null);
        }

        if ("nivel".equals(abrangencia) || "curso".equals(abrangencia)) {
            dados.setClasse(null);
        }
    }

    private String gerarCodigo() {
        List<precario> todos = repository.findAll();
        int maiorNumero = 0;

        for (precario item : todos) {
            String codigo = item.getCodigo();

            if (codigo != null && codigo.matches("SER\\d+")) {
                int numero = Integer.parseInt(codigo.substring(3));
                maiorNumero = Math.max(maiorNumero, numero);
            }
        }

        String novoCodigo;

        do {
            maiorNumero++;
            novoCodigo = String.format("SER%03d", maiorNumero);
        } while (repository.existsByCodigoIgnoreCase(novoCodigo));

        return novoCodigo;
    }
}
