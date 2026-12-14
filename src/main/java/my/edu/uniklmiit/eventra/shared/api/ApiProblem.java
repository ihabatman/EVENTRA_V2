package my.edu.uniklmiit.eventra.shared.api;

import java.util.Map;

public record ApiProblem(
    int status,
    String code,
    String message,
    Map<String, String> fieldErrors
) {
    public ApiProblem {
        fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(fieldErrors);
    }
}
