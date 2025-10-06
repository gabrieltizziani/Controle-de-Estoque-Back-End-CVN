package controle.estoque.CEE.domain.funcionario;

import jakarta.validation.constraints.NotBlank;

public record DadosCadastroFuncionario(
        @NotBlank(message = "O campo nome do funcionário é obrigatório")
        String nomeFuncionario,
        String telefone,
        @NotBlank(message = "O campo cargo é obrigatório")
        String cargo) {
}
