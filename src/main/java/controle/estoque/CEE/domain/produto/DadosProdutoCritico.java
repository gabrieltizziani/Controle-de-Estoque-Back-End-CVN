package controle.estoque.CEE.domain.produto;

import java.math.BigDecimal;

public record DadosProdutoCritico(
        Long id,
        String nomeProduto,
        BigDecimal precoProduto,
        float quantidadeMinimaProduto,
        BigDecimal quantidadeDisponivel,
        String status
) {
    public DadosProdutoCritico(Produto produto, BigDecimal quantidadeDisponivel, String status) {
        this(
                produto.getId(),
                produto.getNomeProduto(),
                produto.getPrecoProduto(),
                produto.getQuantidadeMinimaProduto(),
                quantidadeDisponivel,
                status
        );
    }
}
