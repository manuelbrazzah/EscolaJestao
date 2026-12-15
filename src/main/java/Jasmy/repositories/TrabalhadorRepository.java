package Jasmy.repositories;

import Jasmy.model.trabalhador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrabalhadorRepository extends JpaRepository<trabalhador, Long> {

    boolean existsByNumeroFuncionario(String numeroFuncionario);

    boolean existsByNumeroFuncionarioAndIdNot(String numeroFuncionario, Long id);

    Optional<trabalhador> findByNumeroFuncionario(String numeroFuncionario);
}