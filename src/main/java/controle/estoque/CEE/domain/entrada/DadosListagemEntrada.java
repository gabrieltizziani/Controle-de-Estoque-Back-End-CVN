package controle.estoque.CEE.domain.entrada;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosListagemEntrada(
        Long id,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate dataEntrada,
        String nomeProduto,
        String nomeFornecedor,
        float quantidade,
        String tipoProduto,
        String notaFiscal,
        BigDecimal valorTotal
) {
    public DadosListagemEntrada(Entrada entrada) {
        this(
                entrada.getId(),
                entrada.getDataEntrada(),
                entrada.getProduto().getNomeProduto(),
                entrada.getFornecedor().getNomeFornecedor(),
                entrada.getQuantidade(),
                entrada.getTipoProduto(),
                entrada.getNotaFiscal(),
                entrada.getValorTotal()
        );
    }
}