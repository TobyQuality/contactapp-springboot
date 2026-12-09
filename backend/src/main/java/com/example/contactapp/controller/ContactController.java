package com.example.contactapp.controller;

import com.example.contactapp.dto.ContactRequest;
import com.example.contactapp.dto.ContactResponse;
import com.example.contactapp.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"http://localhost:5173", "https://contactapp-springboot-frontend.onrender.com", "https://contactapp-springboot.onrender.com"})
@RestController
@RequestMapping("/contacts")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public List<ContactResponse> getAllContacts() {
        return contactService.findAll();
    }

    @GetMapping("/{id}")
    public ContactResponse getContactById(@PathVariable Long id) {
        return contactService.findById(id);
    }

    @PostMapping
    public ContactResponse addContact(@RequestBody @Valid ContactRequest contactRequest) {
        return contactService.create(contactRequest);
    }

    @PutMapping("/{id}")
    public ContactResponse updateContact(@PathVariable Long id, @RequestBody @Valid ContactRequest contactRequest) {
        return contactService.update(id, contactRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteContact(@PathVariable Long id) {
        contactService.delete(id);
    }
}
