package my.edu.uniklmiit.eventra.event;

import java.time.LocalDate;

public record CreateEventCommand(String title, String venue, LocalDate proposedDate) {}
