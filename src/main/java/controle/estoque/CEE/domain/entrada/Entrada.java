package controle.estoque.CEE.domain.entrada;

import com.fasterxml.jackson.annotation.JsonFormat;
import controle.estoque.CEE.domain.fornecedor.Fornecedor;
import controle.estoque.CEE.domain.produto.Produto;
import controle.estoque.CEE.domain.produto.ProdutoRepository;
import controle.estoque.CEE.domain.fornecedor.FornecedorRepository;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "entradas")
@Getter
@Setter
@NoArgsConstructor
public class Entrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate dataEntrada;
    private float quantidade;
    private String tipoProduto;
    private String notaFiscal;
    private BigDecimal valorTotal;

    @ManyToOne
    @JoinColumn(name = "produto_id")
    private Produto produto;

    @ManyToOne
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    public Entrada(LocalDate dataEntrada, float quantidade, String tipoProduto, String notaFiscal, Produto produto, Fornecedor fornecedor) {
        this.dataEntrada = dataEntrada;
        this.quantidade = quantidade;
        this.tipoProduto = tipoProduto;
        this.notaFiscal = notaFiscal;
        this.produto = produto;
        this.fornecedor = fornecedor;
    }

    public void calcularValorTotal() {
        if (this.produto != null) {
            this.valorTotal = this.produto.getPrecoProduto().multiply(new BigDecimal(this.quantidade));
        }
    }

    public void atualizarEntrada(DadosAtualizarEntrada dadosAtualizarEntrada, ProdutoRepository produtoRepository, FornecedorRepository fornecedorRepository) {
        if (dadosAtualizarEntrada.dataEntrada() != null) {
            this.dataEntrada = dadosAtualizarEntrada.dataEntrada();
        }
        if (dadosAtualizarEntrada.quantidade() != 0) {
            this.quantidade = dadosAtualizarEntrada.quantidade();
        }
        if (dadosAtualizarEntrada.tipoProduto() != null) {
            this.tipoProduto = dadosAtualizarEntrada.tipoProduto();
        }
        if (dadosAtualizarEntrada.notaFiscal() != null) {
            this.notaFiscal = dadosAtualizarEntrada.notaFiscal();
        }
        if (dadosAtualizarEntrada.nomeProduto() != null) {
            this.produto = produtoRepository.findByNomeProduto(dadosAtualizarEntrada.nomeProduto())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        }
        if (dadosAtualizarEntrada.nomeFornecedor() != null) {
            this.fornecedor = fornecedorRepository.findByNomeFornecedor(dadosAtualizarEntrada.nomeFornecedor())
                    .orElseThrow(() -> new RuntimeException("Fornecedor não encontrado"));
        }
        calcularValorTotal();
    }

}