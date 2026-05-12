package br.com.centralpedidos.exception;

import br.com.centralpedidos.dto.ErrorResponse;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> responderErroDeValidacao(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        return buildResponse(HttpStatus.BAD_REQUEST, "Erro de validacao", details);
    }

    @ExceptionHandler(InvalidAiResponseException.class)
    public ResponseEntity<ErrorResponse> responderPedidoNaoInterpretado(InvalidAiResponseException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Pedido nao interpretado", List.of(exception.getMessage()));
    }

    @ExceptionHandler(AiNotConfiguredException.class)
    public ResponseEntity<ErrorResponse> responderIaNaoConfigurada(AiNotConfiguredException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Servico de IA nao configurado", List.of(exception.getMessage()));
    }

    @ExceptionHandler(AiServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> responderIaIndisponivel(AiServiceUnavailableException exception) {
        return buildResponse(HttpStatus.BAD_GATEWAY, "Servico de IA indisponivel", List.of(exception.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> responderJsonInvalido(HttpMessageNotReadableException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "JSON invalido", List.of("Verifique o corpo da requisicao"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> responderParametroInvalido(MethodArgumentTypeMismatchException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Parametro invalido", List.of("O id do pedido deve ser numerico"));
    }

    @ExceptionHandler(PedidoNotFoundException.class)
    public ResponseEntity<ErrorResponse> responderPedidoNaoEncontrado(PedidoNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "Pedido nao encontrado", List.of(exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> responderErroInesperado(Exception exception) {
        log.error("Erro inesperado", exception);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", List.of("Tente novamente mais tarde"));
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String error, List<String> details) {
        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(),
                status.value(),
                error,
                details
        ));
    }
}
