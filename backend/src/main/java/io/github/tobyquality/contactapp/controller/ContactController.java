package io.github.tobyquality.contactapp.controller;

import io.github.tobyquality.contactapp.dto.ContactRequest;
import io.github.tobyquality.contactapp.dto.ContactResponse;
import io.github.tobyquality.contactapp.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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
    public ResponseEntity<ContactResponse> addContact(@RequestBody @Valid ContactRequest contactRequest) {
        ContactResponse contact = contactService.create(contactRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(contact.id())
                .toUri();
        return ResponseEntity.created(location).body(contact);
    }

    @PutMapping("/{id}")
    public ContactResponse updateContact(@PathVariable Long id, @RequestBody @Valid ContactRequest contactRequest) {
        return contactService.update(id, contactRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteContact(@PathVariable Long id) {
        contactService.delete(id);
    }
}
