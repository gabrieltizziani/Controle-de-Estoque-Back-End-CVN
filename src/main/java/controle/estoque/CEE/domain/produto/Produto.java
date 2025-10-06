package controle.estoque.CEE.domain.produto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "produtos")
@Entity(name = "Produto")
@EqualsAndHashCode(of = "id")
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeProduto;
    private BigDecimal precoProduto;
    private String categoria;
    private float quantidadeMinimaProduto;


    public Produto (DadosCadastroProduto dados){
        this.nomeProduto = dados.nomeProduto();
        this.precoProduto = dados.precoProduto();
        this.categoria = dados.categoria();
        this.quantidadeMinimaProduto = dados.quantidadeMinimaProduto();
    }


    public void atualizarProduto(DadosAtualizarProduto dadosAtualizarProduto) {
        if (dadosAtualizarProduto.nomeProduto() != null){
            this.nomeProduto = dadosAtualizarProduto.nomeProduto();
        }
        if (dadosAtualizarProduto.precoProduto() != null){
            this.precoProduto = dadosAtualizarProduto.precoProduto();
        }
        if (dadosAtualizarProduto.categoria() != null){
            this.categoria = dadosAtualizarProduto.categoria();
        }
        if (dadosAtualizarProduto.quantidadeMinimaProduto() != 0){
            this.quantidadeMinimaProduto = dadosAtualizarProduto.quantidadeMinimaProduto();
        }
    }

    public boolean estaAbaixoDaQuantidadeMinima(BigDecimal quantidadeAtual) {
        return quantidadeAtual.compareTo(BigDecimal.valueOf(this.quantidadeMinimaProduto)) < 0;
    }







}
