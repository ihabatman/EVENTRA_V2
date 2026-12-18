package my.edu.uniklmiit.eventra;

import java.security.Principal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import my.edu.uniklmiit.eventra.InventoryService.*;

@RestController
@RequestMapping("/api/inventory")
class InventoryController {
    private final InventoryService inventory;
    InventoryController(InventoryService inventory) { this.inventory = inventory; }

    @GetMapping
    Catalogue list(Principal actor) {
        return inventory.catalogue(Long.parseLong(actor.getName()));
    }

    @GetMapping("/{id}/image")
    ResponseEntity<byte[]> photo(Principal actor, @PathVariable long id) {
        var photo = inventory.photo(Long.parseLong(actor.getName()), id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.mediaType())).body(photo.image());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    void create(Principal actor, @ModelAttribute Input input, @RequestParam(required=false) MultipartFile image) {
        inventory.save(Long.parseLong(actor.getName()), null, input, image);
    }

    @PatchMapping(value="/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void edit(Principal actor, @PathVariable long id, @ModelAttribute Input input,
              @RequestParam(required=false) MultipartFile image) {
        inventory.save(Long.parseLong(actor.getName()), id, input, image);
    }
}
