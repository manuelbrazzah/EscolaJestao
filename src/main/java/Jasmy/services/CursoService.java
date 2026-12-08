
package Jasmy.services;

import Jasmy.model.curso;
import Jasmy.repositories.CursoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    // Registar curso
    public curso salvar(curso novoCurso) {

        if (cursoRepository.existsByNome(novoCurso.getNome())) {
            throw new RuntimeException("Este curso já está registado!");
        }

        if (cursoRepository.existsByCodigo(novoCurso.getCodigo())) {
            throw new RuntimeException("Este código já está em utilização!");
        }

        novoCurso.setNivelEnsino("II Ciclo");

        return cursoRepository.save(novoCurso);
    }

    // Listar todos os cursos
    public List<curso> listarTodos() {
        return cursoRepository.findAll();
    }

    // Buscar curso por ID
    public curso buscarPorId(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado!"));
    }

    // Atualizar curso
    public curso atualizar(Long id, curso dados) {

        curso existente = buscarPorId(id);

        if (!existente.getNome().equals(dados.getNome())
                && cursoRepository.existsByNome(dados.getNome())) {
            throw new RuntimeException("Este nome já pertence a outro curso!");
        }

        if (!existente.getCodigo().equals(dados.getCodigo())
                && cursoRepository.existsByCodigo(dados.getCodigo())) {
            throw new RuntimeException("Este código já está em utilização!");
        }

        existente.setNome(dados.getNome());
        existente.setCodigo(dados.getCodigo());
        existente.setDescricao(dados.getDescricao());
        existente.setAtivo(dados.getAtivo());

        return cursoRepository.save(existente);
    }

    // Eliminar curso
    public void eliminar(Long id) {
        cursoRepository.deleteById(id);
    }
}
