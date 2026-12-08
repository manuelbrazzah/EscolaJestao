package Jasmy.repositories;

import Jasmy.model.matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatriculaRepository extends JpaRepository<matricula, Long> {

    boolean existsByAluno_IdAndAnoLectivo(Long alunoId, Integer anoLectivo);

}