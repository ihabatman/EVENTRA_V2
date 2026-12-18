package my.edu.uniklmiit.eventra;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import static java.nio.charset.StandardCharsets.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class EventService {
    private final EventRepository events;
    private final EventAccess access;
    private final ObjectMapper json;

    private final InventoryService inventory;

    EventService(EventRepository events, EventAccess access, ObjectMapper json, InventoryService inventory) {
        this.inventory = inventory;
        this.events = events;
        this.access = access;
        this.json = json;
    }

    public record EventInput(String name, LocalDate startDate, LocalDate endDate, String venue, String description) {
        public EventInput {
            if (description == null) description = "";
        }

        void validate() {
            if (name == null || name.isBlank() || name.length() > 160 ||
                venue == null || venue.isBlank() || venue.length() > 200 ||
                startDate == null || endDate == null || startDate.isAfter(endDate) ||
                startDate.getYear() < 1000 || endDate.getYear() > 9999 ||
                description.getBytes(UTF_8).length > 65535) throw new ResponseStatusException(BAD_REQUEST);
        }
    }

    record Created(long id) {}
    record Eligibility(boolean canCreate, boolean canInventory) {}

    Eligibility eligibility(long actor) {
        return new Eligibility(events.eligible(actor, false), inventory.canInventory(actor));
    }

    @Transactional
    public long create(long directorId, UUID key, EventInput input, MultipartFile proposal) {
        // Lock before the first snapshot read so a waiting retry sees the committed receipt.
        if (!events.eligible(directorId, true)) throw new ResponseStatusException(FORBIDDEN);
        input.validate();
        byte[] content = readPdf(proposal);
        byte[] digest = digest(input, content);
        var previous = events.receipt(directorId, key);
        if (previous.isPresent()) {
            if (!Arrays.equals(digest, previous.get().digest())) throw new ResponseStatusException(CONFLICT);
            return previous.get().eventId();
        }
        return events.insert(directorId, key, input, digest, content);
    }

    static byte[] readPdf(MultipartFile proposal) {
        if (proposal.getSize() > 5 * 1024 * 1024) throw new ResponseStatusException(BAD_REQUEST);
        try {
            byte[] bytes = proposal.getBytes();
            int tail = Math.min(1024, bytes.length);
            if (bytes.length != proposal.getSize() || bytes.length < 10 ||
                !new String(bytes, 0, 5, US_ASCII).equals("%PDF-") ||
                !new String(bytes, bytes.length - tail, tail, US_ASCII).stripTrailing().endsWith("%%EOF"))
                throw new ResponseStatusException(BAD_REQUEST);
            return bytes;
        } catch (IOException e) {
            throw new ResponseStatusException(BAD_REQUEST);
        }
    }

    private byte[] digest(EventInput input, byte[] bytes) {
        try {
            var hash = MessageDigest.getInstance("SHA-256");
            hash.update(json.writeValueAsBytes(input));
            return hash.digest(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional(readOnly = true)
    byte[] proposal(long actor, long id) {
        if (!access.isDirector(actor, id)) throw new ResponseStatusException(FORBIDDEN);
        return events.proposal(id);
    }

    @Transactional
    public void edit(long actorId, long eventId, EventInput input) {
        access.lock(eventId);
        if (!access.isDirector(actorId, eventId)) throw new ResponseStatusException(FORBIDDEN);
        if (access.open(actorId,eventId).archived()) throw new ResponseStatusException(CONFLICT);
        input.validate();
        events.edit(eventId, input);
    }
}
