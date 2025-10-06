package controle.estoque.CEE.domain.produto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DadosAtualizarProduto(
        @NotNull
        Long id,
        String nomeProduto,
        @DecimalMin("0.01")
        BigDecimal precoProduto,
        String categoria,
        @DecimalMin("0.01")
        float quantidadeMinimaProduto){



}



