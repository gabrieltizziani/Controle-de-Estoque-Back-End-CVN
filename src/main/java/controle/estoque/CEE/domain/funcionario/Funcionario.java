package controle.estoque.CEE.domain.funcionario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Table(name = "funcionarios")
@Entity(name = "Funcionario")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Funcionario {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeFuncionario;
    private String telefone;
    private String cargo;

    public Funcionario (DadosCadastroFuncionario dados){
        this.nomeFuncionario = dados.nomeFuncionario();
        this.telefone = dados.telefone();
        this.cargo = dados.cargo();
    }

    public void atualizarFuncionario(DadosAtualizarFuncionario dadosAtualizarFuncionario) {
        if (dadosAtualizarFuncionario.nomeFuncionario() != null){
            this.nomeFuncionario = dadosAtualizarFuncionario.nomeFuncionario();
        }
        if (dadosAtualizarFuncionario.telefone() != null){
            this.telefone = dadosAtualizarFuncionario.telefone();
        }
        if (dadosAtualizarFuncionario.cargo() != null){
            this.cargo = dadosAtualizarFuncionario.cargo();
        }
    }
}
