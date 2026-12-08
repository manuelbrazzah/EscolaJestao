
package Jasmy.services;

import Jasmy.model.matricula;
import Jasmy.model.aluno;
import Jasmy.model.curso;
import Jasmy.model.precario;

import Jasmy.repositories.MatriculaRepository;
import Jasmy.repositories.AlunoRepository;
import Jasmy.repositories.CursoRepository;
import Jasmy.repositories.PrecarioRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final PrecarioRepository precarioRepository;

    public MatriculaService(
        MatriculaRepository matriculaRepository,
        AlunoRepository alunoRepository,
        CursoRepository cursoRepository,
        PrecarioRepository precarioRepository
    ) {
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.precarioRepository = precarioRepository;
    }

    // MATRICULA INDIVIDUAL
    public matricula salvar(matricula dados) {

        if (dados.getAluno() == null || dados.getAluno().getId() == null) {
            throw new RuntimeException("Seleccione o aluno!");
        }

        aluno alunoExistente = alunoRepository.findById(
            dados.getAluno().getId()
        ).orElseThrow(() ->
            new RuntimeException("Aluno não encontrado!")
        );

        if (dados.getAnoLectivo() == null) {
            throw new RuntimeException("Informe o ano lectivo!");
        }

        if (dados.getNivelEnsino() == null || dados.getNivelEnsino().isBlank()) {
            throw new RuntimeException("Seleccione o nível de ensino!");
        }

        if (dados.getClasse() == null || dados.getClasse().isBlank()) {
            throw new RuntimeException("Seleccione a classe!");
        }

        if (dados.getTurma() == null || dados.getTurma().isBlank()) {
            throw new RuntimeException("Informe a turma!");
        }

        if (matriculaRepository.existsByAluno_IdAndAnoLectivo(
            alunoExistente.getId(),
            dados.getAnoLectivo()
        )) {
            throw new RuntimeException(
                "Este aluno já possui matrícula neste ano lectivo!"
            );
        }

        boolean segundoCiclo = dados.getNivelEnsino().equals("II Ciclo");

        if (segundoCiclo) {

            if (dados.getCurso() == null || dados.getCurso().getId() == null) {
                throw new RuntimeException("Seleccione o curso!");
            }

            curso cursoExistente = cursoRepository.findById(
                dados.getCurso().getId()
            ).orElseThrow(() ->
                new RuntimeException("Curso não encontrado!")
            );

            if (!Boolean.TRUE.equals(cursoExistente.getAtivo())) {
                throw new RuntimeException("Este curso está inactivo!");
            }

            dados.setCurso(cursoExistente);

        } else {
            dados.setCurso(null);
        }

        Long cursoId = dados.getCurso() != null
            ? dados.getCurso().getId()
            : null;

        precario preco = precarioRepository.findAll().stream()
            .filter(p ->
                Objects.equals(p.getNivelEnsino(), dados.getNivelEnsino()) &&
                Objects.equals(p.getClasse(), dados.getClasse()) &&
                Objects.equals(
                    p.getCurso() != null ? p.getCurso().getId() : null,
                    cursoId
                ) &&
                Boolean.TRUE.equals(p.getAtivo())
            )
            .findFirst()
            .orElseThrow(() ->
                new RuntimeException(
                    "Não existe preço activo configurado para esta classe e curso!"
                )
            );

        dados.setAluno(alunoExistente);
        dados.setPrecoAplicado(preco.getPrecoMatricula());
        dados.setDataMatricula(LocalDate.now());
        dados.setEstado("Activa");

        return matriculaRepository.save(dados);
    }

    // MATRICULA EM LOTE
    public Map<String, Object> salvarEmLote(List<matricula> lista) {

        int totalMatriculados = 0;
        int totalIgnorados = 0;
        int totalErros = 0;

        List<String> mensagens = new ArrayList<>();

        if (lista == null || lista.isEmpty()) {
            throw new RuntimeException("Nenhum aluno foi seleccionado!");
        }

        for (matricula dados : lista) {

            try {

                if (dados.getAluno() == null ||
                    dados.getAluno().getId() == null) {

                    totalErros++;
                    mensagens.add("Um registo não possui aluno válido.");
                    continue;
                }

                boolean jaMatriculado =
                    matriculaRepository.existsByAluno_IdAndAnoLectivo(
                        dados.getAluno().getId(),
                        dados.getAnoLectivo()
                    );

                if (jaMatriculado) {
                    totalIgnorados++;
                    continue;
                }

                salvar(dados);
                totalMatriculados++;

            } catch (Exception erro) {

                totalErros++;

                String nome = "Aluno ID: " +
                    (dados.getAluno() != null
                        ? dados.getAluno().getId()
                        : "desconhecido");

                mensagens.add(nome + " - " + erro.getMessage());
            }
        }

        Map<String, Object> resultado = new HashMap<>();

        resultado.put("totalProcessados", lista.size());
        resultado.put("totalMatriculados", totalMatriculados);
        resultado.put("totalIgnorados", totalIgnorados);
        resultado.put("totalErros", totalErros);
        resultado.put("mensagens", mensagens);

        return resultado;
    }

    public List<matricula> listarTodos() {
        return matriculaRepository.findAll();
    }

    public matricula buscarPorId(Long id) {
        return matriculaRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Matrícula não encontrada!")
            );
    }

    public void eliminar(Long id) {
        matricula existente = buscarPorId(id);
        matriculaRepository.delete(existente);
    }
}
