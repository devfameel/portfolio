package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.BlogPostRequest;
import com.fameel.portfolio.dtos.BlogPostResponse;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.BlogPostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blog-posts")
public class BlogPostController {

    private final BlogPostService service;

    public BlogPostController(BlogPostService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BlogPostResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                 @Valid @RequestBody BlogPostRequest request) {
        return service.create(principal.getUser().getId(), request);
    }

    @GetMapping
    public List<BlogPostResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return service.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public BlogPostResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return service.get(principal.getUser().getId(), id);
    }

    @PutMapping("/{id}")
    public BlogPostResponse update(@AuthenticationPrincipal UserDetailsImpl principal,
                                 @PathVariable Long id, @Valid @RequestBody BlogPostRequest request) {
        return service.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        service.delete(principal.getUser().getId(), id);
    }
}
