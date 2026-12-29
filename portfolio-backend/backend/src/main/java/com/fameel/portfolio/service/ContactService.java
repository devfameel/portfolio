package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.ContactMessageRequest;
import com.fameel.portfolio.dtos.ContactMessageResponse;
import com.fameel.portfolio.dtos.ContactRequest;
import com.fameel.portfolio.dtos.ContactResponse;
import com.fameel.portfolio.entity.Contact;
import com.fameel.portfolio.entity.ContactMessage;
import com.fameel.portfolio.entity.User;
import com.fameel.portfolio.repository.ContactMessageRepository;
import com.fameel.portfolio.repository.ContactRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ContactService {

    private final ContactRepository contacts;
    private final ContactMessageRepository messages;
    private final UserRepository users;

    public ContactService(ContactRepository contacts, ContactMessageRepository messages, UserRepository users) {
        this.contacts = contacts;
        this.messages = messages;
        this.users = users;
    }

    public ContactResponse get(Long ownerId) {
        return toResponse(contacts.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact details not found")));
    }

    @Transactional
    public ContactResponse save(Long ownerId, ContactRequest request) {
        User owner = users.lockById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Contact contact = contacts.findById(ownerId).orElseGet(() -> new Contact(owner));
        contact.update(request.email(), request.linkedInUrl(), request.githubUrl(), request.socialLinks());
        return toResponse(contacts.save(contact));
    }

    @Transactional
    public void delete(Long ownerId) {
        users.lockById(ownerId);
        Contact contact = contacts.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact details not found"));
        contacts.delete(contact);
    }

    @Transactional
    public void sendMessage(Long ownerId, ContactMessageRequest request) {
        if (!contacts.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact details not found");
        }
        User owner = users.getReferenceById(ownerId);
        messages.save(new ContactMessage(owner, request.senderName(), request.senderEmail(), request.message()));
    }

    public List<ContactMessageResponse> listMessages(Long ownerId, int page) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be zero or greater");
        }
        return messages.findByOwner_IdOrderByReceivedAtDescIdDesc(ownerId, PageRequest.of(page, 20))
                .map(message -> new ContactMessageResponse(message.getId(), message.getSenderName(),
                        message.getSenderEmail(), message.getMessage(), message.getReceivedAt()))
                .getContent();
    }

    private ContactResponse toResponse(Contact contact) {
        return new ContactResponse(contact.getId(), contact.getEmail(), contact.getLinkedInUrl(),
                contact.getGithubUrl(), List.copyOf(contact.getSocialLinks()));
    }
}
