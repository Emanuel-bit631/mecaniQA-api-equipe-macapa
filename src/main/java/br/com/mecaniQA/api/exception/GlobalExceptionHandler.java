package br.com.mecaniQA.api.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<Map<String, Object>> dadosInvalidos(
            DadosInvalidosException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> naoEncontrado(
            RecursoNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RecursoEmUsoException.class)
    public ResponseEntity<Map<String, Object>> emUso(
            RecursoEmUsoException e) {
        return resposta(HttpStatus.CONFLICT, e.getMessage());
    }

    // Vínculo criado entre a verificação do Service e a exclusão: o banco barra pela FK.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> violacaoIntegridade(
            DataIntegrityViolationException e) {
        return resposta(HttpStatus.CONFLICT,
                "Operação viola a integridade dos dados vinculados.");
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> erroBanco(
            DataAccessException e) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro ao acessar o banco de dados MySQL.");
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> estadoInvalido(
            IllegalStateException e) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno ao processar a requisição.");
    }

    private ResponseEntity<Map<String, Object>> resposta(
            HttpStatus status, String mensagem) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("timestamp", LocalDateTime.now().toString());
        corpo.put("status", status.value());
        corpo.put("erro", status.getReasonPhrase());
        corpo.put("mensagem", mensagem);
        return ResponseEntity.status(status).body(corpo);
    }
}
