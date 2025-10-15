package controle.estoque.CEE.domain.produto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByNomeProdutoContainingIgnoreCase(String nomeProduto);
    Optional<Produto> findByNomeProduto(String nomeProduto);

    @Query("SELECT COALESCE(SUM(e.quantidade), 0) FROM Entrada e WHERE e.produto.id = :produtoId")
    BigDecimal totalEntradas(@Param("produtoId") Long produtoId);

    @Query("SELECT COALESCE(SUM(s.quantidade), 0) FROM Saida s WHERE s.produto.id = :produtoId")
    BigDecimal  totalSaidas(@Param("produtoId") Long produtoId);

    List<Produto> findAllByOrderByNomeProdutoAsc();

    boolean existsByNomeProdutoIgnoreCase(String nomeProduto);
}
