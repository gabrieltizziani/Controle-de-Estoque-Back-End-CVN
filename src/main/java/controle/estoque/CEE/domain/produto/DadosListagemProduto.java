package controle.estoque.CEE.domain.produto;
import java.math.BigDecimal;
public record DadosListagemProduto(Long id, String nomeProduto, BigDecimal precoProduto, String categoria, Float quantidadeMinimaProduto) {

    public DadosListagemProduto(Produto produto) {
        this(produto.getId(), produto.getNomeProduto(), produto.getPrecoProduto(), produto.getCategoria(), produto.getQuantidadeMinimaProduto());
    }
}
