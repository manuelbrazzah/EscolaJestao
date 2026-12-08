
package Jasmy.repositories;

import Jasmy.model.precario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrecarioRepository extends JpaRepository<precario, Long> {

    boolean existsByNivelEnsinoAndClasseAndCurso_Id(
        String nivelEnsino,
        String classe,
        Long cursoId
    );
}
