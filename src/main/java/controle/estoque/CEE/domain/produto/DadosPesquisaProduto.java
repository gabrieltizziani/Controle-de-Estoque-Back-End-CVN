package controle.estoque.CEE.domain.produto;

import java.math.BigDecimal;

public record DadosPesquisaProduto(Long id, String nomeProduto, BigDecimal precoProduto, String categoria, Float quantidadeMinimaProduto) {
    public DadosPesquisaProduto(Produto produto) {
        this(produto.getId(), produto.getNomeProduto(), produto.getPrecoProduto(), produto.getCategoria(), produto.getQuantidadeMinimaProduto());
    }

}

