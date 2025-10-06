package controle.estoque.CEE.domain.produto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record DadosCadastroProduto(
        @NotBlank(message = "O campo nome do produto é obrigatório")
        String nomeProduto,
        @NotNull(message = "O campo preço do produto é obrigatório") @DecimalMin("0.01")
        BigDecimal precoProduto,
        @NotNull(message = "O campo quantidade minima do produto é obrigatório") @DecimalMin("0.00")
        float quantidadeMinimaProduto,
        String categoria) {

}
