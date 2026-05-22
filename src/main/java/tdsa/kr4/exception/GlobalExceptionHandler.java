package tdsa.kr4.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CustomExceptionA.class)
    public ResponseEntity<ErrorResponse> handleCustomExceptionA(CustomExceptionA ex,
                                                                HttpServletRequest request) {
        log.warn("CustomExceptionA at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(CustomExceptionA.STATUS, ex.getMessage(), request, null);
    }

    @ExceptionHandler(CustomExceptionB.class)
    public ResponseEntity<ErrorResponse> handleCustomExceptionB(CustomExceptionB ex,
                                                                HttpServletRequest request) {
        log.warn("CustomExceptionB at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(CustomExceptionB.STATUS, ex.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .sorted()
                .toList();
        log.warn("Validation failed at {}: {}", request.getRequestURI(), details);
        return build(HttpStatus.UNPROCESSABLE_ENTITY, "Request validation failed", request, details);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message,
                                                HttpServletRequest request, List<String> details) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                details);
        return ResponseEntity.status(status).body(body);
    }
}
