package controle.estoque.CEE.domain.saida;

import com.fasterxml.jackson.annotation.JsonFormat;
import controle.estoque.CEE.domain.produto.Produto;
import controle.estoque.CEE.domain.produto.ProdutoRepository;
import controle.estoque.CEE.domain.funcionario.Funcionario;
import controle.estoque.CEE.domain.funcionario.FuncionarioRepository;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "Saida")
@Table(name = "saidas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Saida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate data;

    @ManyToOne
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    @ManyToOne
    @JoinColumn(name = "produto_id")
    private Produto produto;

    private float quantidade;
    private String tipoProduto;
    private String motivo;
    private BigDecimal valorTotal;

    public void calcularValorTotal() {
        if (this.produto != null) {
            this.valorTotal = this.produto.getPrecoProduto().multiply(new BigDecimal(this.quantidade));
        }
    }

    public void atualizarSaida(DadosAtualizarSaida dadosAtualizarSaida, ProdutoRepository produtoRepository, FuncionarioRepository funcionarioRepository) {
        if (dadosAtualizarSaida.data() != null) {
            this.data = dadosAtualizarSaida.data();
        }
        if (dadosAtualizarSaida.nomeFuncionario() != null) {
            this.funcionario = funcionarioRepository.findByNomeFuncionario(dadosAtualizarSaida.nomeFuncionario())
                    .orElseThrow(() -> new RuntimeException("Funcionario não encontrado"));
        }
        if (dadosAtualizarSaida.nomeProduto() != null) {
            this.produto = produtoRepository.findByNomeProduto(dadosAtualizarSaida.nomeProduto())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        }
        if (dadosAtualizarSaida.quantidade() != 0) {
            this.quantidade = dadosAtualizarSaida.quantidade();
        }
        if (dadosAtualizarSaida.tipoProduto() != null) {
            this.tipoProduto = dadosAtualizarSaida.tipoProduto();
        }
        if (dadosAtualizarSaida.motivo() != null) {
            this.motivo = dadosAtualizarSaida.motivo();
        }
        calcularValorTotal();
    }


}
