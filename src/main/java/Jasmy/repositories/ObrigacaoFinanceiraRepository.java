
package Jasmy.repositories;

import Jasmy.model.obrigacao_financeira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObrigacaoFinanceiraRepository
        extends JpaRepository<obrigacao_financeira, Long> {

    List<obrigacao_financeira> findByAlunoId(Long alunoId);

    List<obrigacao_financeira> findByTrabalhadorId(Long trabalhadorId);

    List<obrigacao_financeira> findByEstado(String estado);

    boolean existsByOrigemIdAndOrigemTipoAndAlunoIdAndCategoria(
            Long origemId,
            String origemTipo,
            Long alunoId,
            String categoria
    );

    // Verificar se o aluno já possui obrigação de propina naquele mês
    boolean existsByAlunoIdAndCategoriaAndMesReferencia(
            Long alunoId,
            String categoria,
            String mesReferencia
    );

    // Consultar obrigações de propinas de determinado mês
    List<obrigacao_financeira> findByCategoriaAndMesReferencia(
            String categoria,
            String mesReferencia
    );
}
