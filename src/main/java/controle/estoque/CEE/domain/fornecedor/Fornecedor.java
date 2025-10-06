package controle.estoque.CEE.domain.fornecedor;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Table(name = "fornecedores")
@Entity(name = "Fornecedor")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Fornecedor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeFornecedor;
    private String cnpj;
    private String telefone;
    private String gmail;

    public Fornecedor(DadosCadastroFornecedor dados) {
        this.nomeFornecedor = dados.nomeFornecedor();
        this.cnpj = dados.cnpj();
        this.telefone = dados.telefone();
        this.gmail = dados.gmail();
    }

    public void atualizarInformacao(DadosAtualizarFornecedor dadosAtualizarFornecedor) {
        if (dadosAtualizarFornecedor.nomeFornecedor() != null){
            this.nomeFornecedor = dadosAtualizarFornecedor.nomeFornecedor();
        }
        if (dadosAtualizarFornecedor.cnpj() != null){
            this.cnpj = dadosAtualizarFornecedor.cnpj();
        }
        if (dadosAtualizarFornecedor.telefone() != null){
            this.telefone = dadosAtualizarFornecedor.telefone();
        }
        if (dadosAtualizarFornecedor.gmail() != null){
            this.gmail = dadosAtualizarFornecedor.gmail();
        }
    }
}
