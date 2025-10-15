package controle.estoque.CEE.infra.exception;

import java.time.LocalDateTime;

public record ErroResponse(
        String status,
        String mensagem,
        String detalhe,
        LocalDateTime timestamp
) {
    public ErroResponse(String status, String mensagem, String detalhe) {
        this(status, mensagem, detalhe, LocalDateTime.now());
    }
}
