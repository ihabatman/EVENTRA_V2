package my.edu.uniklmiit.eventra;

import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class InventoryService {
    private final InventoryRepository inventory;
    InventoryService(InventoryRepository inventory) { this.inventory = inventory; }

    record Input(String name, String category, String description, String location, Integer total, Integer damaged, Long version) {}
    record Item(long id, String name, String category, String description, String location,
                int total, int damaged, int usable, String code, long version) {}
    record Catalogue(boolean canManage, List<Item> items) {}
    record Photo(byte[] image, String mediaType) {}

    public void requireSrc(long actor) {
        if (!inventory.access(actor).manager()) throw new ResponseStatusException(FORBIDDEN);
    }

    void lockActiveSrc(long actor) {
        if (!inventory.lockActiveSrc(actor)) throw new ResponseStatusException(FORBIDDEN);
    }

    public int usable(long typeId) { return inventory.usable(typeId); }

    boolean canInventory(long actor) {
        var access = inventory.access(actor);
        return access.manager() || access.assigned();
    }

    Catalogue catalogue(long actor) {
        var access = inventory.access(actor);
        if (!access.manager() && !access.assigned()) throw new ResponseStatusException(FORBIDDEN);
        return new Catalogue(access.manager(), inventory.items());
    }

    Photo photo(long actor, long id) {
        if (!canInventory(actor)) throw new ResponseStatusException(FORBIDDEN);
        return inventory.photo(id);
    }

    @Transactional
    public void save(long actor, Long id, Input input, MultipartFile image) {
        lockActiveSrc(actor);
        if (id != null && input.version() == null) throw new ResponseStatusException(BAD_REQUEST);
        if (invalid(input.name(),160) || invalid(input.category(),100) || invalid(input.description(),4000)
            || invalid(input.location(),200) || input.total() == null || input.damaged() == null
            || input.damaged() < 0 || input.damaged() > input.total()) throw new ResponseStatusException(BAD_REQUEST);
        if (image == null && id == null) throw new ResponseStatusException(BAD_REQUEST);
        Photo photo = image == null ? null : validate(image);
        if (id == null) inventory.create(input, photo);
        else inventory.edit(id, input, photo);
    }

    private boolean invalid(String text, int limit) {
        return text == null || text.isBlank() || text.length() > limit;
    }

    private Photo validate(MultipartFile file) {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) throw new ResponseStatusException(BAD_REQUEST);
        try (var source = file.getInputStream(); var stream = new MemoryCacheImageInputStream(source)) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new ResponseStatusException(BAD_REQUEST);
            var reader = readers.next();
            try {
                String type = "image/" + reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                if (!(type.equals("image/png") || type.equals("image/jpeg")) || !type.equals(file.getContentType()))
                    throw new ResponseStatusException(BAD_REQUEST);
                reader.setInput(stream);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 25_000_000)
                    throw new ResponseStatusException(BAD_REQUEST);
                reader.read(0);
                return new Photo(file.getBytes(), type);
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new ResponseStatusException(BAD_REQUEST);
        }
    }
}
