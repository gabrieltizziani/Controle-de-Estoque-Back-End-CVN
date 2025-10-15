package controle.estoque.CEE.domain.funcionario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    Optional<Funcionario> findByNomeFuncionario(String nomeFuncionario);

    List<Funcionario> findByNomeFuncionarioContainingIgnoreCase(String nomeFuncionario);

    boolean existsByNomeFuncionarioIgnoreCase (String nomeFuncionario);
}
