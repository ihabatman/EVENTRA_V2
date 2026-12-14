package my.edu.uniklmiit.eventra.shared.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ApiProblemTest {

    @Test
    void exposesStableShapeAndCopiesFieldErrors() {
        Map<String, String> mutableErrors = new LinkedHashMap<>();
        mutableErrors.put("title", "Title is required.");

        ApiProblem problem = new ApiProblem(
            400,
            "validation_failed",
            "Review the highlighted fields and try again.",
            mutableErrors
        );
        mutableErrors.put("venue", "Venue is required.");

        assertThat(problem.status()).isEqualTo(400);
        assertThat(problem.code()).isEqualTo("validation_failed");
        assertThat(problem.message()).isEqualTo("Review the highlighted fields and try again.");
        assertThat(problem.fieldErrors()).containsExactly(Map.entry("title", "Title is required."));
    }

    @Test
    void replacesMissingFieldErrorsWithEmptyMap() {
        ApiProblem problem = new ApiProblem(404, "not_found", "Not found.", null);

        assertThat(problem.fieldErrors()).isEmpty();
    }
}
