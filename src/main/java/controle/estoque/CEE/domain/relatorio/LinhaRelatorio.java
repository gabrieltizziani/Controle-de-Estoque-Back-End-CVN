package controle.estoque.CEE.domain.relatorio;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LinhaRelatorio(
        LocalDate data,
        String nomeProduto,
        String fornecedorOuFuncionario,
        float quantidade,
        BigDecimal valorTotal
) {}
