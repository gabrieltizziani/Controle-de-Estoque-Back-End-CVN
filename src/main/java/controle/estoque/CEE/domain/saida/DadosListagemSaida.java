package controle.estoque.CEE.domain.saida;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosListagemSaida(
        Long id,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate data,
        String nomeProduto,
        String nomeFuncionario,
        float quantidade,
        String tipoProduto,
        String motivo,
        BigDecimal valorTotal
) {
    public DadosListagemSaida(Saida saida) {
        this(
                saida.getId(),
                saida.getData(),
                saida.getProduto().getNomeProduto(),
                saida.getFuncionario().getNomeFuncionario(),
                saida.getQuantidade(),
                saida.getTipoProduto(),
                saida.getMotivo(),
                saida.getValorTotal()
        );
    }
}
