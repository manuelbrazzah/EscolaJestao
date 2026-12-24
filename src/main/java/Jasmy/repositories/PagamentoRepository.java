package Jasmy.repositories;

import Jasmy.model.pagamento;
import Jasmy.model.obrigacao_financeira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagamentoRepository extends JpaRepository<pagamento, Long> {

    List<pagamento> findByObrigacao(obrigacao_financeira obrigacao);

    List<pagamento> findByObrigacaoId(Long obrigacaoId);
}