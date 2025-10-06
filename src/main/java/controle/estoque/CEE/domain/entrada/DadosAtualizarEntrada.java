package controle.estoque.CEE.domain.entrada;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DadosAtualizarEntrada(
        @NotNull Long id,
        @NotNull
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate dataEntrada,
        @NotBlank String nomeProduto,
        @NotBlank String nomeFornecedor,
        @NotNull float quantidade,
        String tipoProduto,
        String notaFiscal
) {
}
