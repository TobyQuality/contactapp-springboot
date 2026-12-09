package com.example.contactapp.controller;

import com.example.contactapp.exception.ContactNotFoundException;
import com.example.contactapp.model.Contact;
import com.example.contactapp.service.ContactService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class ContactControllerTest {
    private ContactService contactService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        contactService = mock(ContactService.class);
        mockMvc = standaloneSetup(new ContactController(contactService)).build();
    }

    @Test
    void getContactByIdReturnsContactWhenFound() throws Exception {
        Contact contact = new Contact();
        contact.setId(1L);
        contact.setName("Ada Lovelace");
        contact.setEmail("ada@example.com");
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
}
