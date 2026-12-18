package com.mtg.commander.webapp;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CardArtControllerTest {
    @TempDir Path directory;

    @Test
    void servesOnlySafeLocalJpegs() throws Exception {
        byte[] bytes = {1, 2, 3};
        Files.write(directory.resolve("Card name.jpg"), bytes);
        CardArtController controller = new CardArtController(directory.toString());

        ResponseEntity<Resource> response = controller.image("Card name.jpg");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_JPEG);
        try (InputStream input = response.getBody().getInputStream()) {
            assertThat(input.readAllBytes()).isEqualTo(bytes);
        }
        assertThat(controller.image("../secret.jpg").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(controller.image("C:\\secret.jpg").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(controller.image("missing.jpg").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(controller.image("Card name.txt").getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        mvc.perform(get("/api/card-art/Card name.jpg"))
                .andExpect(status().isOk()).andExpect(content().bytes(bytes));
        mvc.perform(get("/api/card-art/missing.jpg")).andExpect(status().isNotFound());
    }
}
