package com.example.contactapp;

import com.example.contactapp.repository.ContactRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "jwt.secret=test-only-secret-that-is-long-enough-for-hs256",
        "spring.datasource.url=jdbc:h2:mem:contactapp-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.show-sql=false"
})
class ContactappApplicationTests {
    private static final String VALID_CONTACT_JSON = """
            {"name":"Ada Lovelace","email":"ada@example.com","phone":"123"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ContactRepository contactRepository;

    @BeforeEach
    void clearContacts() {
        contactRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void createsContactAndReturnsSavedContact() throws Exception {
        MvcResult result = mockMvc.perform(post("/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CONTACT_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.phone").value("123"))
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        long id = response.get("id").asLong();

        mockMvc.perform(get("/contacts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"));
    }

    @Test
    void rejectsContactWithInvalidEmail() throws Exception {
        mockMvc.perform(post("/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ada Lovelace","email":"not-an-email","phone":"123"}
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(0, contactRepository.count());
    }

    @Test
    void returnsNotFoundForMissingContact() throws Exception {
        mockMvc.perform(get("/contacts/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void allowsAnonymousUsersToPerformContactCrud() throws Exception {
        MvcResult result = mockMvc.perform(post("/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CONTACT_JSON))
                .andExpect(status().isOk())
                .andReturn();
        long id = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id")
                .asLong();

        mockMvc.perform(get("/contacts/{id}", id))
                .andExpect(status().isOk());

        mockMvc.perform(put("/contacts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ada Byron","email":"ada.byron@example.com","phone":"456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada Byron"));

        mockMvc.perform(delete("/contacts/{id}", id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/contacts/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void appliesCentralCorsConfigurationToContactsAndAuthEndpoints() throws Exception {
        mockMvc.perform(options("/contacts")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "https://contactapp-springboot-frontend.onrender.com")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "https://contactapp-springboot-frontend.onrender.com"));
    }
}
