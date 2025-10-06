package controle.estoque.CEE.domain.saida;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DadosAtualizarSaida(
        @NotNull
        Long id,
        @NotNull
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate data,
        @NotBlank
        String nomeFuncionario,
        @NotBlank
        String nomeProduto,
        @NotNull
        Float quantidade,
        String tipoProduto,
        String motivo

) {}
