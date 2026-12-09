package com.example.contactapp.service;

import com.example.contactapp.exception.ContactNotFoundException;
import com.example.contactapp.model.Contact;
import com.example.contactapp.repository.ContactRepository;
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
    public List<Contact> findAll() {
        return contactRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Contact findById(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
    }

    @Transactional
    public Contact create(Contact contact) {
        return contactRepository.save(contact);
    }

    @Transactional
    public Contact update(Long id, Contact contactDetails) {
        Contact contact = findById(id);
        contact.setName(contactDetails.getName());
        contact.setEmail(contactDetails.getEmail());
        contact.setPhone(contactDetails.getPhone());
        return contactRepository.save(contact);
    }

    @Transactional
    public void delete(Long id) {
        contactRepository.deleteById(id);
    }
}
