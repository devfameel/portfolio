package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.TestimonialRequest;
import com.fameel.portfolio.dtos.TestimonialResponse;
import com.fameel.portfolio.entity.Testimonial;
import com.fameel.portfolio.repository.TestimonialRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TestimonialService {

    private final TestimonialRepository entries;
    private final UserRepository users;

    public TestimonialService(TestimonialRepository entries, UserRepository users) {
        this.entries = entries;
        this.users = users;
    }

    public List<TestimonialResponse> list(Long ownerId) {
        return entries.findByOwner_IdOrderByIdDesc(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public TestimonialResponse get(Long ownerId, Long id) {
        return toResponse(requireEntry(ownerId, id));
    }

    @Transactional
    public TestimonialResponse create(Long ownerId, TestimonialRequest request) {
        Testimonial entry = new Testimonial(users.getReferenceById(ownerId));
        entry.update(request.authorName(), request.authorRole(), request.quote());
        return toResponse(entries.save(entry));
    }

    @Transactional
    public TestimonialResponse update(Long ownerId, Long id, TestimonialRequest request) {
        Testimonial entry = requireEntry(ownerId, id);
        entry.update(request.authorName(), request.authorRole(), request.quote());
        return toResponse(entry);
    }

    @Transactional
    public void delete(Long ownerId, Long id) {
        entries.delete(requireEntry(ownerId, id));
    }

    private Testimonial requireEntry(Long ownerId, Long id) {
        return entries.findByIdAndOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Testimonial not found"));
    }

    private TestimonialResponse toResponse(Testimonial entry) {
        return new TestimonialResponse(entry.getId(), entry.getAuthorName(), entry.getAuthorRole(), entry.getQuote());
    }
}
