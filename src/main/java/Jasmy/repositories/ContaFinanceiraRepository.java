
package Jasmy.repositories;

import Jasmy.model.conta_financeira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContaFinanceiraRepository extends JpaRepository<conta_financeira, Long> {

    List<conta_financeira> findByEstadoIgnoreCase(String estado);

    List<conta_financeira> findByEstadoIgnoreCaseOrderByNomeAsc(String estado);
}
