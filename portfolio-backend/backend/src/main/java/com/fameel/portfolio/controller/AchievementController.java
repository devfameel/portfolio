package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.AchievementRequest;
import com.fameel.portfolio.dtos.AchievementResponse;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.AchievementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achievements")
public class AchievementController {

    private final AchievementService service;

    public AchievementController(AchievementService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AchievementResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                 @Valid @RequestBody AchievementRequest request) {
        return service.create(principal.getUser().getId(), request);
    }

    @GetMapping
    public List<AchievementResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return service.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public AchievementResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return service.get(principal.getUser().getId(), id);
    }

    @PutMapping("/{id}")
    public AchievementResponse update(@AuthenticationPrincipal UserDetailsImpl principal,
                                 @PathVariable Long id, @Valid @RequestBody AchievementRequest request) {
        return service.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        service.delete(principal.getUser().getId(), id);
    }
}
