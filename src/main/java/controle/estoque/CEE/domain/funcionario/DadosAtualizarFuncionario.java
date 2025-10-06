package controle.estoque.CEE.domain.funcionario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DadosAtualizarFuncionario(
        @NotNull
        Long id,
        String nomeFuncionario,
        String telefone,

        String cargo){
}
