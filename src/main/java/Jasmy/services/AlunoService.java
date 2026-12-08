
package Jasmy.services;

import Jasmy.model.aluno;
import Jasmy.repositories.AlunoRepository;
import Jasmy.ValidacaoAcademica;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;

    public AlunoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    // Registar aluno
    public aluno salvar(aluno aluno) {

        ValidacaoAcademica.validar(
            aluno.getNivelEnsino(),
            aluno.getClasse()
        );

        return alunoRepository.save(aluno);
    }

    // Listar todos os alunos
    public List<aluno> listarTodos() {
        return alunoRepository.findAll();
    }

    // Atualizar aluno
    public aluno atualizar(Long id, aluno dadosAluno) {

        aluno alunoExistente = alunoRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Aluno não encontrado!")
                );

        ValidacaoAcademica.validar(
            dadosAluno.getNivelEnsino(),
            dadosAluno.getClasse()
        );

        alunoExistente.setNomeCompleto(dadosAluno.getNomeCompleto());
        alunoExistente.setNumeroProcesso(dadosAluno.getNumeroProcesso());
        alunoExistente.setDataNascimento(dadosAluno.getDataNascimento());
        alunoExistente.setSexo(dadosAluno.getSexo());
        alunoExistente.setContacto(dadosAluno.getContacto());
        alunoExistente.setNomeEncarregado(dadosAluno.getNomeEncarregado());
        alunoExistente.setContactoEncarregado(dadosAluno.getContactoEncarregado());
        alunoExistente.setNivelEnsino(dadosAluno.getNivelEnsino());
        alunoExistente.setClasse(dadosAluno.getClasse());
        alunoExistente.setTurma(dadosAluno.getTurma());
        alunoExistente.setAnoLectivo(dadosAluno.getAnoLectivo());

        return alunoRepository.save(alunoExistente);
    }

    // Eliminar aluno
    public void eliminar(Long id) {

        if (!alunoRepository.existsById(id)) {
            throw new RuntimeException("Aluno não encontrado!");
        }

        alunoRepository.deleteById(id);
    }
}
