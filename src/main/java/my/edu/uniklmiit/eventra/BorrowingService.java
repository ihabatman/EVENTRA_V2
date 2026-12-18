package my.edu.uniklmiit.eventra;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class BorrowingService {
    private final BorrowingRepository requests;
    private final InventoryService inventory;
    private final RosterRepository roster;

    BorrowingService(BorrowingRepository requests, InventoryService inventory, RosterRepository roster) {
        this.requests = requests;
        this.inventory = inventory;
        this.roster = roster;
    }

    record Line(BigDecimal typeId, BigDecimal quantity) {}
    record Input(String purpose, String remarks, LocalDate startDate, LocalDate endDate, List<Line> lines) {}
    record Decision(String outcome, String explanation, Boolean override) {}
    record Department(long id, String name) {}
    record Header(long id, String eventName, String department, String purpose, String remarks,
                  LocalDate startDate, LocalDate endDate, String status, String explanation,
                  boolean overCapacity, boolean canDecide) {}
    record Item(long typeId, String name, int quantity) {}
    record View(@JsonUnwrapped Header header, List<Item> lines) {}
    record Page(List<Department> departments, List<InventoryService.Item> items, List<View> requests) {}

    private View view(Header header) {
        return new View(header, requests.lines(header.id()));
    }

    @Transactional(readOnly=true)
    public Page list(long actor, Long event) {
        List<Department> led = event == null ? List.of() : requests.led(actor,event);
        return new Page(led, led.isEmpty() ? List.of() : inventory.catalogue(actor).items(),
            requests.visible(actor,event,null).stream().map(this::view).toList());
    }

    @Transactional(readOnly=true)
    public View detail(long actor, long id) {
        return requests.visible(actor,null,id).stream().findFirst().map(this::view)
            .orElseThrow(() -> new ResponseStatusException(FORBIDDEN));
    }

    private boolean validDate(LocalDate date) {
        return date != null && date.getYear() >= 1000 && date.getYear() <= 9999;
    }

    @Transactional
    public void create(long actor, long event, long department, Input input) {
        boolean archived = requests.lockEvent(event);
        if (!roster.leads(event,department,actor)) throw new ResponseStatusException(FORBIDDEN);
        if (archived) throw new ResponseStatusException(CONFLICT);
        if (input.purpose() == null || input.purpose().isBlank() || input.purpose().length() > 2000
            || (input.remarks() != null && input.remarks().length() > 2000)
            || !validDate(input.startDate()) || !validDate(input.endDate()) || input.startDate().isAfter(input.endDate())
            || input.lines() == null || input.lines().isEmpty()) throw new ResponseStatusException(BAD_REQUEST);

        var quantities = new TreeMap<Long,Integer>();
        for (var line : input.lines()) {
            if (line == null || line.typeId() == null || line.quantity() == null)
                throw new ResponseStatusException(BAD_REQUEST);
            try {
                long type = line.typeId().longValueExact();
                int quantity = line.quantity().intValueExact();
                if (quantity <= 0 || quantities.put(type,quantity) != null) throw new ResponseStatusException(BAD_REQUEST);
            } catch (ArithmeticException invalidNumber) {
                throw new ResponseStatusException(BAD_REQUEST);
            }
        }
        quantities.forEach((type,quantity) -> {
            if (quantity > inventory.usable(type)) throw new ResponseStatusException(BAD_REQUEST);
        });
        requests.insert(actor,event,department,input);
    }

    // READ_COMMITTED ensures that after waiting on a type lock we see the preceding approval,
    // including approvals for a different event. Each transaction acquires type locks in ID order.
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void decide(long actor, long requestId, Decision input) {
        inventory.requireSrc(actor);
        boolean archived = requests.lockEvent(requests.eventOf(requestId));
        var request = requests.lockRequest(requestId);
        // Access may have changed while queued. Hold the current authorization through commit.
        if (actor == request.requester() || !requests.lockActiveSrc(actor))
            throw new ResponseStatusException(FORBIDDEN);
        if (archived || !"PENDING".equals(request.status())) throw new ResponseStatusException(CONFLICT);
        boolean reject = "REJECTED".equals(input.outcome());
        boolean explained = input.explanation() != null && !input.explanation().isBlank();
        if ((!reject && !"APPROVED".equals(input.outcome())) || (reject && !explained)
            || (input.explanation() != null && input.explanation().length() > 2000))
            throw new ResponseStatusException(BAD_REQUEST);

        boolean over = false;
        if (!reject) {
            for (var item : requests.lines(requestId)) {
                int usable = inventory.usable(item.typeId());
                long peak = peak(requests.overlaps(item.typeId(),request));
                if (peak + item.quantity() > usable) over = true;
            }
            if (over && !(Boolean.TRUE.equals(input.override()) && explained))
                throw new ResponseStatusException(UNPROCESSABLE_CONTENT);
        }
        requests.finish(actor,requestId,input,over);
    }

    private long peak(List<BorrowingRepository.Usage> loans) {
        var changes = new TreeMap<LocalDate,Long>();
        for (var loan : loans) {
            changes.merge(loan.startDate(),loan.quantity(),Long::sum);
            changes.merge(loan.endDate().plusDays(1),-loan.quantity(),Long::sum);
        }
        long active = 0, peak = 0;
        for (long delta : changes.values()) {
            active += delta;
            peak = Math.max(peak,active);
        }
        return peak;
    }
}
