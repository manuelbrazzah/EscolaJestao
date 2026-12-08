
package Jasmy.services;

import Jasmy.model.professor;
import Jasmy.repositories.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;

    public ProfessorService(ProfessorRepository professorRepository) {
        this.professorRepository = professorRepository;
    }

    // Registar professor
    public professor salvar(professor professor) {
        return professorRepository.save(professor);
    }

    // Listar todos os professores
    public List<professor> listarTodos() {
        return professorRepository.findAll();
    }

    // Actualizar professor
    public professor atualizar(Long id, professor dadosProfessor) {

        professor professorExistente = professorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado!"));

        professorExistente.setNomeCompleto(dadosProfessor.getNomeCompleto());
        professorExistente.setNumeroAgente(dadosProfessor.getNumeroAgente());
        professorExistente.setDataNascimento(dadosProfessor.getDataNascimento());
        professorExistente.setSexo(dadosProfessor.getSexo());
        professorExistente.setContacto(dadosProfessor.getContacto());
        professorExistente.setEmail(dadosProfessor.getEmail());
        professorExistente.setEspecialidade(dadosProfessor.getEspecialidade());
        professorExistente.setNivelEnsino(dadosProfessor.getNivelEnsino());
        professorExistente.setDataAdmissao(dadosProfessor.getDataAdmissao());

        return professorRepository.save(professorExistente);
    }

    // Eliminar professor
    public void eliminar(Long id) {

        if (!professorRepository.existsById(id)) {
            throw new RuntimeException("Professor não encontrado!");
        }

        professorRepository.deleteById(id);
    }
}
