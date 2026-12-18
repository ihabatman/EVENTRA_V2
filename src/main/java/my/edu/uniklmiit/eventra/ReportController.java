package my.edu.uniklmiit.eventra;

import java.security.Principal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import my.edu.uniklmiit.eventra.ReportService.*;

@RestController
@RequestMapping("/api/events/{event}/reports")
class ReportController {
    private final ReportService reports;

    ReportController(ReportService reports) { this.reports = reports; }

    @GetMapping
    Page list(Principal user, @PathVariable long event) {
        return reports.list(Long.parseLong(user.getName()),event);
    }

    @GetMapping("/{id}/file")
    ResponseEntity<byte[]> download(Principal user, @PathVariable long event, @PathVariable long id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=report-" + id + ".pdf")
            .body(reports.download(Long.parseLong(user.getName()),event,id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void create(Principal user, @PathVariable long event, @ModelAttribute Input body,
                @RequestParam(required=false) MultipartFile attachment) {
        reports.save(Long.parseLong(user.getName()),event,null,body,attachment);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void edit(Principal user, @PathVariable long event, @PathVariable long id, @ModelAttribute Input body,
              @RequestParam(required=false) MultipartFile attachment) {
        reports.save(Long.parseLong(user.getName()),event,id,body,attachment);
    }
}
