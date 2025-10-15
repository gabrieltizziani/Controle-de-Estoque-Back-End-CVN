package controle.estoque.CEE.infra.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    // ERROS DE VALIDAÇÃO (campos obrigatórios, @NotBlank etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> tratarErroValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        for (FieldError erro : ex.getFieldErrors()) {
            erros.put(erro.getField(), erro.getDefaultMessage());
        }

        return ResponseEntity.badRequest()
                .body(new ErroResponse("erro", "Erro de validação", erros.toString()));
    }

    // RECURSO NÃO ENCONTRADO
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Object> tratarErro404(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse("erro", "Recurso não encontrado", ex.getMessage()));
    }

    // VIOLAÇÃO DE INTEGRIDADE (Ex: nome duplicado, chave única)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> tratarErroIntegridade(DataIntegrityViolationException ex) {
        String mensagem = "Violação de integridade de dados.";

        if (ex.getMessage() != null && (ex.getMessage().contains("unique") || ex.getMessage().contains("duplic"))) {
            mensagem = "Já existe um produto com este nome.";
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErroResponse("erro", mensagem, ex.getClass().getSimpleName()));
    }

    // ERROS NÃO PREVISTOS
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> tratarErroGeral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse("erro", "Erro interno no servidor", ex.getMessage()));
    }
}
