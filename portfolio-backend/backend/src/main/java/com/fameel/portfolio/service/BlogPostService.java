package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.BlogPostRequest;
import com.fameel.portfolio.dtos.BlogPostResponse;
import com.fameel.portfolio.entity.BlogPost;
import com.fameel.portfolio.repository.BlogPostRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BlogPostService {

    private final BlogPostRepository entries;
    private final UserRepository users;

    public BlogPostService(BlogPostRepository entries, UserRepository users) {
        this.entries = entries;
        this.users = users;
    }

    public List<BlogPostResponse> list(Long ownerId) {
        return entries.findByOwner_IdOrderByIdDesc(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public BlogPostResponse get(Long ownerId, Long id) {
        return toResponse(requireEntry(ownerId, id));
    }

    @Transactional
    public BlogPostResponse create(Long ownerId, BlogPostRequest request) {
        BlogPost entry = new BlogPost(users.getReferenceById(ownerId));
        entry.update(request.title(), request.content());
        return toResponse(entries.save(entry));
    }

    @Transactional
    public BlogPostResponse update(Long ownerId, Long id, BlogPostRequest request) {
        BlogPost entry = requireEntry(ownerId, id);
        entry.update(request.title(), request.content());
        return toResponse(entry);
    }

    @Transactional
    public void delete(Long ownerId, Long id) {
        entries.delete(requireEntry(ownerId, id));
    }

    private BlogPost requireEntry(Long ownerId, Long id) {
        return entries.findByIdAndOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blog post not found"));
    }

    private BlogPostResponse toResponse(BlogPost entry) {
        return new BlogPostResponse(entry.getId(), entry.getTitle(), entry.getContent());
    }
}
