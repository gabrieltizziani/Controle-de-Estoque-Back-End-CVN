package controle.estoque.CEE.domain.saida;

import controle.estoque.CEE.domain.relatorio.LinhaRelatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;


public interface SaidaRepository extends JpaRepository<Saida, Long> {
    @Query("""
        SELECT new controle.estoque.CEE.domain.relatorio.LinhaRelatorio(
            s.data, p.nomeProduto, f.nomeFuncionario, s.quantidade, s.valorTotal)
        FROM Saida s
        JOIN s.produto p
        JOIN s.funcionario f
        WHERE s.data BETWEEN :dataInicio AND :dataFim
        AND (:nomeFuncionario IS NULL OR f.nomeFuncionario = :nomeFuncionario)
        ORDER BY s.data DESC
    """)
    List<LinhaRelatorio> gerarRelatorioSaida(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("nomeFuncionario") String nomeFuncionario);


    @Query("SELECT s.data, COUNT(s) " +
            "FROM Saida s " +
            "WHERE s.data BETWEEN :inicioSemana AND :fimSemana " +
            "GROUP BY s.data ORDER BY s.data")
    List<Object[]> contarSaidasPorDia(@Param("inicioSemana") LocalDate inicioSemana,
                                      @Param("fimSemana") LocalDate fimSemana);

    @Query("SELECT MONTH(s.data), COUNT(s) " +
            "FROM Saida s " +
            "WHERE YEAR(s.data) = :ano " +
            "GROUP BY MONTH(s.data) ORDER BY MONTH(s.data)")
    List<Object[]> contarSaidasPorMes(@Param("ano") int ano);

    @Query("SELECT YEAR(s.data), COUNT(s) " +
            "FROM Saida s " +
            "GROUP BY YEAR(s.data) ORDER BY YEAR(s.data)")
    List<Object[]> contarSaidasPorAno();


}
