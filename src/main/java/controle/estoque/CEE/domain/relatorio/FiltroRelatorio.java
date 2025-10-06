package controle.estoque.CEE.domain.relatorio;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record FiltroRelatorio(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate dataInicial,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate dataFinal,

        String tipoRelatorio, // "entrada" ou "saida"

        String nomeFornecedorOuFuncionario // opcional, pode ser null
) {}
