
package Jasmy.repositories;

import Jasmy.model.movimento_financeiro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimentoFinanceiroRepository
        extends JpaRepository<movimento_financeiro, Long> {

    List<movimento_financeiro> findByTipoOrderByDataDescIdDesc(String tipo);

    List<movimento_financeiro> findAllByOrderByDataDescIdDesc();

    boolean existsByOrigemAndOrigemPagamentoId(
        String origem,
        Long origemPagamentoId
    );

    List<movimento_financeiro> findByContaFinanceiraId(Long contaFinanceiraId);
}
