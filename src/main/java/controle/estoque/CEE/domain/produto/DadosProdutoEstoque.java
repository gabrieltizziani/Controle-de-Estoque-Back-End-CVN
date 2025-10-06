package controle.estoque.CEE.domain.produto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record DadosProdutoEstoque(
        String nome,
        BigDecimal valorTotalEstoque,
        BigDecimal quantidadeDisponivel
) {
    public DadosProdutoEstoque(Produto produto, BigDecimal quantidadeDisponivel) {
        this(produto.getNomeProduto(),
                produto.getPrecoProduto().multiply(quantidadeDisponivel).setScale(2, RoundingMode.HALF_UP),
                quantidadeDisponivel);
    }

}

