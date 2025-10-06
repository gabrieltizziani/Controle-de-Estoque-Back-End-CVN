package controle.estoque.CEE.domain.fornecedor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DadosCadastroFornecedor(
        @NotBlank(message = "O campo nome do fornecedor é obrigatório")
        String nomeFornecedor,
        @Pattern(
                regexp = "(^$|\\d{11}|\\d{14}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2})",
                message = "Formato CNPJ/CPF é inválido"
        )
        String cnpj,
        String telefone,
        String gmail) {

}