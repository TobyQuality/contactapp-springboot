package io.github.tobyquality.contactapp.controller;

import io.github.tobyquality.contactapp.dto.ContactRequest;
import io.github.tobyquality.contactapp.dto.ContactResponse;
import io.github.tobyquality.contactapp.exception.ContactNotFoundException;
import io.github.tobyquality.contactapp.service.ContactService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class ContactControllerTest {
    private ContactService contactService;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        contactService = mock(ContactService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(new ContactController(contactService))
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void getContactByIdReturnsContactWhenFound() throws Exception {
        ContactResponse contact = new ContactResponse(1L, "Ada Lovelace", "ada@example.com", null);
        when(contactService.findById(1L)).thenReturn(contact);

        mockMvc.perform(get("/contacts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"));
    }

    @Test
    void getContactByIdReturnsNotFoundWhenMissing() throws Exception {
        when(contactService.findById(1L)).thenThrow(new ContactNotFoundException(1L));

        mockMvc.perform(get("/contacts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createContactRejectsInvalidEmail() throws Exception {
        String requestBody = """
                {"name":"Ada Lovelace","email":"not-an-email","phone":""}
                """;

        mockMvc.perform(post("/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/contacts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(contactService);
    }

    @Test
    void createContactAcceptsValidRequestAndReturnsResponseDto() throws Exception {
        ContactRequest request = new ContactRequest("Ada Lovelace", "ada@example.com", "123");
        ContactResponse response = new ContactResponse(1L, "Ada Lovelace", "ada@example.com", "123");
        when(contactService.create(request)).thenReturn(response);

        mockMvc.perform(post("/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ada Lovelace","email":"ada@example.com","phone":"123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/contacts/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.phone").value("123"));
    }
}
