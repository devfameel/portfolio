package com.fameel.portfolio.dtos;

import java.util.List;

public record PublicPortfolioResponse(
        ProfileDetails profile, String photoUrl, String resumeUrl, ContactLinks contact,
        List<ProjectResponse> projects, List<SkillResponse> skills, List<ExperienceResponse> experiences,
        List<EducationResponse> education, List<AchievementResponse> achievements,
        List<BlogPostResponse> blogPosts, List<TestimonialResponse> testimonials
) {
    public record ProfileDetails(String name, String title, String bio, String location) {}
    public record ContactLinks(String email, String linkedInUrl, String githubUrl, List<String> socialLinks) {}
}
