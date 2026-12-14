package my.edu.uniklmiit.eventra.event;

import java.time.LocalDate;

public record EventSummary(String publicId, String title, String venue, LocalDate proposedDate, EventStatus status) {
    static EventSummary from(Event event) {
        return new EventSummary(event.getPublicId(), event.getTitle(), event.getVenue(),
            event.getProposedDate(), event.getStatus());
    }
}
