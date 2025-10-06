package controle.estoque.CEE.domain.saida;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record DadosCadastroSaida(
        @NotNull (message = "O campo data é obrigatório")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate data,
        @NotBlank (message = "O campo nome funcionário é obrigatório")
        String nomeFuncionario,
        @NotBlank (message = "O campo nome do produto é obrigatório")
        String nomeProduto,
        @NotNull (message = "O campo quantidade é obrigatório")
        float quantidade,
        String tipoProduto,
        String motivo

) {}
