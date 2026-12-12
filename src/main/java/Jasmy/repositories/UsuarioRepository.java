
package Jasmy.repositories;

import Jasmy.model.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<usuario, Long> {

    Optional<usuario> findByEmail(String email);

    List<usuario> findByEstado(String estado);

}
