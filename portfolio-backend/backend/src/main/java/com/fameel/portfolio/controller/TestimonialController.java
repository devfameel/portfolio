package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.TestimonialRequest;
import com.fameel.portfolio.dtos.TestimonialResponse;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.TestimonialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/testimonials")
public class TestimonialController {

    private final TestimonialService service;

    public TestimonialController(TestimonialService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TestimonialResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                 @Valid @RequestBody TestimonialRequest request) {
        return service.create(principal.getUser().getId(), request);
    }

    @GetMapping
    public List<TestimonialResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return service.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public TestimonialResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return service.get(principal.getUser().getId(), id);
    }

    @PutMapping("/{id}")
    public TestimonialResponse update(@AuthenticationPrincipal UserDetailsImpl principal,
                                 @PathVariable Long id, @Valid @RequestBody TestimonialRequest request) {
        return service.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        service.delete(principal.getUser().getId(), id);
    }
}
