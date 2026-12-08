
package Jasmy.services;

import Jasmy.model.precario;
import Jasmy.model.curso;
import Jasmy.repositories.PrecarioRepository;
import Jasmy.repositories.CursoRepository;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class PrecarioService {

    private final PrecarioRepository precarioRepository;
    private final CursoRepository cursoRepository;

    public PrecarioService(
        PrecarioRepository precarioRepository,
        CursoRepository cursoRepository
    ) {
        this.precarioRepository = precarioRepository;
        this.cursoRepository = cursoRepository;
    }

    // Validar os dados do precário
    private void validar(precario dados, Long idAtual) {

        if (dados.getNivelEnsino() == null ||
            dados.getNivelEnsino().isBlank()) {
            throw new RuntimeException("Informe o nível de ensino!");
        }

        if (dados.getClasse() == null ||
            dados.getClasse().isBlank()) {
            throw new RuntimeException("Informe a classe!");
        }

        if (dados.getPrecoMatricula() == null ||
            dados.getPrecoMatricula().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("O preço da matrícula não pode ser negativo!");
        }

        if (dados.getPrecoConfirmacao() == null ||
            dados.getPrecoConfirmacao().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("O preço da confirmação não pode ser negativo!");
        }

        boolean segundoCiclo = dados.getNivelEnsino().equals("II Ciclo");

        if (segundoCiclo && dados.getCurso() == null) {
            throw new RuntimeException("Selecione o curso do II Ciclo!");
        }

        if (!segundoCiclo) {
            dados.setCurso(null);
        } else {
            Long cursoId = dados.getCurso().getId();

            if (cursoId == null) {
                throw new RuntimeException("Curso inválido!");
            }

            curso cursoExistente = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado!"));

            if (!Boolean.TRUE.equals(cursoExistente.getAtivo())) {
                throw new RuntimeException("Este curso está inactivo!");
            }

            dados.setCurso(cursoExistente);
        }

        // Evitar preços repetidos para a mesma classe e curso
        boolean duplicado = precarioRepository.findAll().stream()
            .anyMatch(p ->
                Objects.equals(p.getNivelEnsino(), dados.getNivelEnsino()) &&
                Objects.equals(p.getClasse(), dados.getClasse()) &&
                Objects.equals(
                    p.getCurso() != null ? p.getCurso().getId() : null,
                    dados.getCurso() != null ? dados.getCurso().getId() : null
                ) &&
                !Objects.equals(p.getId(), idAtual)
            );

        if (duplicado) {
            throw new RuntimeException(
                "Já existe um preço configurado para esta classe e curso!"
            );
        }
    }

    // Registar preço
    public precario salvar(precario novoPrecario) {

        validar(novoPrecario, null);

        novoPrecario.setAtivo(true);

        return precarioRepository.save(novoPrecario);
    }

    // Listar todos os preços
    public List<precario> listarTodos() {
        return precarioRepository.findAll();
    }

    // Buscar preço por ID
    public precario buscarPorId(Long id) {
        return precarioRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Preço não encontrado!")
            );
    }

    // Actualizar preço
    public precario atualizar(Long id, precario dados) {

        precario existente = buscarPorId(id);

        validar(dados, id);

        existente.setNivelEnsino(dados.getNivelEnsino());
        existente.setClasse(dados.getClasse());
        existente.setCurso(dados.getCurso());
        existente.setPrecoMatricula(dados.getPrecoMatricula());
        existente.setPrecoConfirmacao(dados.getPrecoConfirmacao());
        existente.setAtivo(dados.getAtivo());

        return precarioRepository.save(existente);
    }

    // Eliminar preço
    public void eliminar(Long id) {
        precario existente = buscarPorId(id);
        precarioRepository.delete(existente);
    }
}
