
    package Jasmy.repositories; 

import Jasmy.model.curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CursoRepository extends JpaRepository<curso, Long> {

    boolean existsByNome(String nome);

    boolean existsByCodigo(String codigo);
}
