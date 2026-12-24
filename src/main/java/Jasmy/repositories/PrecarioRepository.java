

package Jasmy.repositories;

import Jasmy.model.precario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrecarioRepository extends JpaRepository<precario, Long> {

    Optional<precario> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    List<precario> findAllByOrderByNomeAsc();

    List<precario> findByAtivoTrueOrderByNomeAsc();

    List<precario> findByAtivoFalseOrderByNomeAsc();

    List<precario> findByCategoriaIgnoreCase(String categoria);

    List<precario> findByNivelEnsinoIgnoreCase(String nivelEnsino);

    List<precario> findByPeriodicidadeIgnoreCase(String periodicidade);

    List<precario> findByCurso_Id(Long cursoId);

    List<precario> findByNivelEnsinoIgnoreCaseAndAtivoTrue(
        String nivelEnsino
    );
}



