package my.edu.uniklmiit.eventra;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Transactional
class InventoryTest extends Scenario {
    static final String PATH = "/api/inventory";

    JsonNode catalogue(MockHttpSession actor) throws Exception {
        var response = mvc.perform(get(PATH).session(actor)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        return json.readTree(response.getContentAsString());
    }

    int save(MockHttpSession actor, String suffix, String location, int damage, byte[] photo) throws Exception {
        var request = multipart(suffix.isEmpty() ? HttpMethod.POST : HttpMethod.PATCH, PATH + suffix);
        if (photo != null) request.file(new MockMultipartFile("image", "chair.png", "image/png", photo));
        return status(request.session(actor).with(csrf()).param("name", "Chair").param("category", "Furniture")
            .param("description", "Folding").param("location", location).param("total", "50")
            .param("damaged", String.valueOf(damage)));
    }

    @Test void stableQrAfterEdit() throws Exception {
        var src = signIn("src");
        var eligibility = mvc.perform(get("/api/events/eligibility").session(src)).andReturn().getResponse();
        assertTrue(json.readTree(eligibility.getContentAsString()).get("canInventory").asBoolean());
        var image = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", image);
        assertEquals(400, save(src, "", "Hall", 5, new byte[]{1}));
        assertEquals(400, save(src, "", "Hall", 5, null));
        assertEquals(201, save(src, "", "Hall", 5, image.toByteArray()));
        var data = catalogue(src);
        assertTrue(data.get("canManage").asBoolean());
        var chair = data.get("items").get(0);
        assertFalse(chair.get("code").asString().isBlank());
        String suffix = "/" + chair.get("id").asLong();
        assertEquals(204, save(src, suffix, "Store", 5, null));
        var edited = catalogue(src).get("items").get(0);
        assertEquals("Store", edited.get("location").asString());
        for (String field : new String[]{"name","category","description","total","damaged","code","id"})
            assertEquals(chair.get(field), edited.get(field));

        var leader = signIn("leader");
        var member = signIn("student");
        assertEquals(403, save(leader, suffix, "Office", 0, null));
        assertEquals(403, save(leader, "", "Office", 0, image.toByteArray()));
        for (int invalid : new int[]{51,-1}) assertEquals(400, save(src, suffix, "Office", invalid, null));
        db.update("delete from appointments where account_id=2 and event_id=1");
        for (var actor : new MockHttpSession[]{member, leader}) {
            var view = catalogue(actor);
            assertFalse(view.get("canManage").asBoolean());
            assertEquals(45, view.get("items").get(0).get("usable").asInt());
            assertEquals("Store", view.get("items").get(0).get("location").asString());
            var response = mvc.perform(get(PATH + suffix + "/image").session(actor)).andReturn().getResponse();
            assertArrayEquals(image.toByteArray(), response.getContentAsByteArray());
        }
        assertEquals(204, save(src, suffix, "Store", 50, null));
        assertEquals(0, catalogue(member).get("items").get(0).get("usable").asInt());
        db.update("update events set archived=true where id=2");
        assertEquals(403, status(get(PATH).session(member)));
        db.update("update accounts set active=false where is_src");
        assertEquals(403, save(src, suffix, "Office", 0, null));
    }

    @Test void unrelatedAccounts() throws Exception {
        assertEquals(401, status(get(PATH)));
        for (String name : new String[]{"admin","unassigned","director","hicom"}) {
            var actor = signIn(name);
            assertEquals(403, status(get(PATH).session(actor)));
            assertEquals(403, status(get(PATH + "/1/image").session(actor)));
        }
    }
}
