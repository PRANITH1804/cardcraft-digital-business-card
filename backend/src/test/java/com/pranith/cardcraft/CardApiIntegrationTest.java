package com.pranith.cardcraft;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CardApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ---------- auth ----------

    @Test
    void registerThenLoginReturnsToken() throws Exception {
        String email = uniqueEmail();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Test User", "email", email, "password", "Password@123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyString())));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", "Password@123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is(email)));
    }

    @Test
    void duplicateRegistrationReturns409() throws Exception {
        String email = uniqueEmail();
        register(email);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Again", "email", email, "password", "Password@123"))))
                .andExpect(status().isConflict());
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        String email = uniqueEmail();
        register(email);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", "not-the-password"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cardsEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    // ---------- card CRUD ----------

    @Test
    void ownerCanCreateReadUpdateAndDeleteCard() throws Exception {
        String token = register(uniqueEmail());

        MvcResult created = mockMvc.perform(post("/api/cards")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(validCard())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.fullName", is("Test User")))
                .andExpect(jsonPath("$.shareUrl", startsWith("http://localhost:5173/c/")))
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/cards").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        Map<String, Object> changes = validCard();
        changes.put("jobTitle", "Senior Java Developer");
        mockMvc.perform(put("/api/cards/" + id)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(changes)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle", is("Senior Java Developer")));

        mockMvc.perform(delete("/api/cards/" + id).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/cards/" + id).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotAccessAnotherUsersCard() throws Exception {
        String ownerToken = register(uniqueEmail());
        String otherToken = register(uniqueEmail());
        long id = createCard(ownerToken).get("id").asLong();

        mockMvc.perform(get("/api/cards/" + id).header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/cards/" + id)
                        .header("Authorization", bearer(otherToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(validCard())))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/cards/" + id).header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidCardReturns400WithFieldDetails() throws Exception {
        String token = register(uniqueEmail());
        Map<String, Object> bad = validCard();
        bad.put("fullName", "");
        bad.put("website", "javascript:alert(1)");
        bad.put("themeColor", "blue");

        mockMvc.perform(post("/api/cards")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.fullName", not(emptyString())))
                .andExpect(jsonPath("$.details.website", not(emptyString())))
                .andExpect(jsonPath("$.details.themeColor", not(emptyString())));
    }

    // ---------- public card, QR code, vCard ----------

    @Test
    void publicCardIsReadableWithoutLogin() throws Exception {
        String slug = createCard(register(uniqueEmail())).get("slug").asText();

        mockMvc.perform(get("/api/public/cards/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Test User")));
    }

    @Test
    void unknownSlugReturns404() throws Exception {
        mockMvc.perform(get("/api/public/cards/doesnotexist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void qrEndpointReturnsPngImage() throws Exception {
        String slug = createCard(register(uniqueEmail())).get("slug").asText();

        MvcResult result = mockMvc.perform(get("/api/public/cards/" + slug + "/qr").param("size", "256"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn();

        byte[] png = result.getResponse().getContentAsByteArray();
        assertTrue(png.length > 100, "PNG should not be empty");
        // PNG files start with the bytes 0x89 'P' 'N' 'G'
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 'P', png[1]);
        assertEquals((byte) 'N', png[2]);
        assertEquals((byte) 'G', png[3]);
    }

    @Test
    void qrEndpointRejectsInvalidSize() throws Exception {
        String slug = createCard(register(uniqueEmail())).get("slug").asText();
        mockMvc.perform(get("/api/public/cards/" + slug + "/qr").param("size", "5000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void vcardDownloadContainsContactDetails() throws Exception {
        String slug = createCard(register(uniqueEmail())).get("slug").asText();

        mockMvc.perform(get("/api/public/cards/" + slug + "/vcard"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().string(containsString("BEGIN:VCARD")))
                .andExpect(content().string(containsString("FN:Test User")))
                .andExpect(content().string(containsString("END:VCARD")));
    }

    // ---------- avatar upload / storage ----------

    @Test
    void ownerCanUploadAvatarImage() throws Exception {
        String token = register(uniqueEmail());
        long id = createCard(token).get("id").asLong();
        MockMultipartFile image = new MockMultipartFile("file", "me.png", "image/png", new byte[]{1, 2, 3, 4});

        mockMvc.perform(multipart("/api/cards/" + id + "/avatar").file(image)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl", startsWith("http://localhost:8080/uploads/")));
    }

    @Test
    void avatarUploadRejectsNonImageFiles() throws Exception {
        String token = register(uniqueEmail());
        long id = createCard(token).get("id").asLong();
        MockMultipartFile notAnImage = new MockMultipartFile("file", "notes.txt", "text/plain", "hello".getBytes());

        mockMvc.perform(multipart("/api/cards/" + id + "/avatar").file(notAnImage)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest());
    }

    // ---------- helpers ----------

    private String register(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Test User", "email", email, "password", "Password@123"))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private com.fasterxml.jackson.databind.JsonNode createCard(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/cards")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(validCard())))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private Map<String, Object> validCard() {
        Map<String, Object> card = new HashMap<>();
        card.put("fullName", "Test User");
        card.put("jobTitle", "Java Developer");
        card.put("company", "Example Pvt Ltd");
        card.put("email", "test.user@example.com");
        card.put("phone", "+91 98765 43210");
        card.put("website", "https://example.com");
        card.put("linkedin", "https://linkedin.com/in/test-user");
        card.put("github", "https://github.com/test-user");
        card.put("location", "Chennai, India");
        card.put("bio", "Building things for the web.");
        card.put("themeColor", "#2563eb");
        return card;
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static String uniqueEmail() {
        return "user." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }
}
