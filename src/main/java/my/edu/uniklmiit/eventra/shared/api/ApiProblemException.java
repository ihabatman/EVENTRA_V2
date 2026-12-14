package my.edu.uniklmiit.eventra.shared.api;

import org.springframework.http.HttpStatus;

public class ApiProblemException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public ApiProblemException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
