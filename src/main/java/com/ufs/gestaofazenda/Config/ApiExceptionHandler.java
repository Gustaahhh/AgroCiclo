package com.ufs.gestaofazenda.Config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        var erros = exception.getBindingResult().getAllErrors().stream()
                .map(erro -> erro.getDefaultMessage() == null
                        ? "Verifique os dados informados."
                        : erro.getDefaultMessage())
                .toList();
        return handleExceptionInternal(exception, Map.of("erros", erros), headers, status, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integridade(DataIntegrityViolationException exception) {
        log.debug("Violação de integridade na operação", exception);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem",
                        "Operação bloqueada por duplicidade, histórico ou vínculo dependente."));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> negocio(ResponseStatusException exception) {
        if (exception.getStatusCode().is5xxServerError()) {
            log.error("Falha interna na operação", exception);
            return ResponseEntity.status(exception.getStatusCode()).headers(exception.getHeaders())
                    .body(Map.of("mensagem", "Não foi possível concluir a operação."));
        }
        String mensagem = exception.getReason();
        return ResponseEntity.status(exception.getStatusCode()).headers(exception.getHeaders())
                .body(Map.of("mensagem", mensagem == null ? "Operação indisponível." : mensagem));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Falha interna no processamento da requisição", exception);
            body = Map.of("mensagem", "Não foi possível concluir a operação.");
        }
        return super.handleExceptionInternal(exception, body, headers, status, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> acessoNegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("mensagem", "Você não tem permissão para executar esta operação."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> inesperado(
            Exception exception, HttpServletRequest request) {
        log.error("Falha inesperada no processamento de {}", request.getMethod(), exception);
        return ResponseEntity.internalServerError()
                .body(Map.of("mensagem", "Não foi possível concluir a operação."));
    }
}
