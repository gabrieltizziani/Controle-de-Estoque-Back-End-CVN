package controle.estoque.CEE.domain.entrada;

import controle.estoque.CEE.domain.relatorio.LinhaRelatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface EntradaRepository extends JpaRepository<Entrada, Long> {

    @Query("""
        SELECT new controle.estoque.CEE.domain.relatorio.LinhaRelatorio(
            e.dataEntrada, p.nomeProduto, f.nomeFornecedor, e.quantidade, e.valorTotal)
        FROM Entrada e
        JOIN e.produto p
        JOIN e.fornecedor f
        WHERE e.dataEntrada BETWEEN :dataInicio AND :dataFim
        AND (:nomeFornecedor IS NULL OR f.nomeFornecedor = :nomeFornecedor)
        ORDER BY e.dataEntrada DESC
    """)
    List<LinhaRelatorio> gerarRelatorioEntrada(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("nomeFornecedor") String nomeFornecedor);


    @Query("SELECT e.dataEntrada, COUNT(e) " +
            "FROM Entrada e " +
            "WHERE e.dataEntrada BETWEEN :inicioSemana AND :fimSemana " +
            "GROUP BY e.dataEntrada ORDER BY e.dataEntrada")
    List<Object[]> contarEntradasPorDia(@Param("inicioSemana") LocalDate inicioSemana,
                                        @Param("fimSemana") LocalDate fimSemana);

    @Query("SELECT MONTH(e.dataEntrada), COUNT(e) " +
            "FROM Entrada e " +
            "WHERE YEAR(e.dataEntrada) = :ano " +
            "GROUP BY MONTH(e.dataEntrada) ORDER BY MONTH(e.dataEntrada)")
    List<Object[]> contarEntradasPorMes(@Param("ano") int ano);

    @Query("SELECT YEAR(e.dataEntrada), COUNT(e) " +
            "FROM Entrada e " +
            "GROUP BY YEAR(e.dataEntrada) ORDER BY YEAR(e.dataEntrada)")
    List<Object[]> contarEntradasPorAno();

}
