package io.github.tobyquality.contactapp.service;

import io.github.tobyquality.contactapp.dto.ContactRequest;
import io.github.tobyquality.contactapp.dto.ContactResponse;
import io.github.tobyquality.contactapp.exception.ContactNotFoundException;
import io.github.tobyquality.contactapp.model.Contact;
import io.github.tobyquality.contactapp.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {
    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> findAll() {
        return contactRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContactResponse findById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
        return toResponse(contact);
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        Contact contact = new Contact();
        applyRequest(contact, request);
        return toResponse(contactRepository.save(contact));
    }

    @Transactional
    public ContactResponse update(Long id, ContactRequest request) {
        Contact contact = findContactById(id);
        applyRequest(contact, request);
        return toResponse(contactRepository.save(contact));
    }

    @Transactional
    public void delete(Long id) {
        contactRepository.deleteById(id);
    }

    private Contact findContactById(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
    }

    private void applyRequest(Contact contact, ContactRequest request) {
        contact.setName(request.name());
        contact.setEmail(request.email());
        contact.setPhone(request.phone());
    }

    private ContactResponse toResponse(Contact contact) {
        return new ContactResponse(
                contact.getId(),
                contact.getName(),
                contact.getEmail(),
                contact.getPhone());
    }
}
