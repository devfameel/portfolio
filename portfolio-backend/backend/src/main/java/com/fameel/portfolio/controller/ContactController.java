package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.ContactMessageRequest;
import com.fameel.portfolio.dtos.ContactMessageResponse;
import com.fameel.portfolio.dtos.ContactRequest;
import com.fameel.portfolio.dtos.ContactResponse;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contact;

    public ContactController(ContactService contact) {
        this.contact = contact;
    }

    @GetMapping
    public ContactResponse get(@AuthenticationPrincipal UserDetailsImpl principal) {
        return contact.get(principal.getUser().getId());
    }

    @PutMapping
    public ContactResponse save(@AuthenticationPrincipal UserDetailsImpl principal,
                                @Valid @RequestBody ContactRequest request) {
        return contact.save(principal.getUser().getId(), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal) {
        contact.delete(principal.getUser().getId());
    }

    @PostMapping("/{ownerId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public void sendMessage(@PathVariable Long ownerId, @Valid @RequestBody ContactMessageRequest request) {
        contact.sendMessage(ownerId, request);
    }

    @GetMapping("/messages")
    public List<ContactMessageResponse> listMessages(@AuthenticationPrincipal UserDetailsImpl principal,
                                                     @RequestParam(defaultValue = "0") int page) {
        return contact.listMessages(principal.getUser().getId(), page);
    }
}
