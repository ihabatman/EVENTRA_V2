package my.edu.uniklmiit.eventra.event;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEventRequest(
    @NotBlank @Size(max = 150) String title,
    @NotBlank @Size(max = 150) String venue,
    @NotNull @FutureOrPresent LocalDate proposedDate
) {
    CreateEventCommand toCommand() { return new CreateEventCommand(title, venue, proposedDate); }
}
