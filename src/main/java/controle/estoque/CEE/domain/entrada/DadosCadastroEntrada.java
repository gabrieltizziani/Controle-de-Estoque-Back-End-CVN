package controle.estoque.CEE.domain.entrada;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record DadosCadastroEntrada(
        @NotNull (message = "O campo data é obrigatório")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate dataEntrada,
        @NotBlank (message = "O campo nome do produto é obrigatório")
        String nomeProduto,
        @NotBlank (message = "O campo nome do fornecedor é obrigatório")
        String nomeFornecedor,
        @NotNull (message = "O campo quantidade é obrigatório")
        float quantidade,
        String tipoProduto,
        String notaFiscal

) {}
