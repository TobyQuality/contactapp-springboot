package com.example.contactapp.controller;

import com.example.contactapp.model.Contact;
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
    public List<Contact> getAllContacts() {
        return contactService.findAll();
    }

    @GetMapping("/{id}")
    public Contact getContactById(@PathVariable Long id) {
        return contactService.findById(id);
    }

    @PostMapping
    public Contact addContact(@RequestBody @Valid Contact contact) {
        return contactService.create(contact);
    }

    @PutMapping("/{id}")
    public Contact updateContact(@PathVariable Long id, @RequestBody @Valid Contact contactDetails) {
        return contactService.update(id, contactDetails);
    }

    @DeleteMapping("/{id}")
    public void deleteContact(@PathVariable Long id) {
        contactService.delete(id);
    }
}
