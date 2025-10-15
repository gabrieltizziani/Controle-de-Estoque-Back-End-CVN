package controle.estoque.CEE.domain.fornecedor;

import controle.estoque.CEE.domain.funcionario.Funcionario;
import controle.estoque.CEE.domain.produto.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {
    Optional<Fornecedor> findByNomeFornecedor(String nomeFornecedor);

    List<Fornecedor> findByNomeFornecedorContainingIgnoreCase(String nomeFornecedor);

    boolean existsByNomeFornecedorIgnoreCase(String nomeFornecedor);
}
