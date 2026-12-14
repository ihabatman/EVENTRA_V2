package my.edu.uniklmiit.eventra.shared.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiProblemException.class)
    ResponseEntity<ApiProblem> handleProblem(ApiProblemException exception) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiProblem(
            exception.getStatus().value(), exception.getCode(), exception.getMessage(), Map.of()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiProblem> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage())
        );
        ApiProblem problem = new ApiProblem(
            HttpStatus.BAD_REQUEST.value(),
            "validation_failed",
            "Review the highlighted fields and try again.",
            fieldErrors
        );
        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiProblem> handleStatus(ResponseStatusException exception) {
        int status = exception.getStatusCode().value();
        String code = status == HttpStatus.NOT_FOUND.value() ? "not_found" : "request_rejected";
        String message = exception.getReason() == null ? "The request could not be completed." : exception.getReason();
        return ResponseEntity.status(exception.getStatusCode())
            .body(new ApiProblem(status, code, message, Map.of()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiProblem> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ApiProblem(
            HttpStatus.BAD_REQUEST.value(), "validation_failed", exception.getMessage(), Map.of()
        ));
    }
}
