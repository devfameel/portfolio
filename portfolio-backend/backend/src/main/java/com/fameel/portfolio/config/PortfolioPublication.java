package com.fameel.portfolio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Server-side publication choices. Every collection and file is private by default. */
@ConfigurationProperties("portfolio.publish")
public record PortfolioPublication(
        Long ownerId, boolean profile, Long photoId, Long resumeId, Set<ContactField> contactFields,
        List<Long> projectIds, Set<Long> projectImageIds, List<Long> skillIds, Map<Long, String> skillPhotoDigests,
        List<Long> experienceIds, Map<Long, String> experienceImageDigests, List<Long> educationIds,
        List<Long> achievementIds, List<Long> blogPostIds, List<Long> testimonialIds
) {
    public enum ContactField { EMAIL, LINKEDIN, GITHUB, SOCIAL }

    public PortfolioPublication {
        contactFields = orEmpty(contactFields);
        projectIds = orEmpty(projectIds);
        projectImageIds = orEmpty(projectImageIds);
        skillIds = orEmpty(skillIds);
        skillPhotoDigests = skillPhotoDigests == null ? Map.of() : Map.copyOf(skillPhotoDigests);
        experienceIds = orEmpty(experienceIds);
        experienceImageDigests = experienceImageDigests == null ? Map.of() : Map.copyOf(experienceImageDigests);
        educationIds = orEmpty(educationIds);
        achievementIds = orEmpty(achievementIds);
        blogPostIds = orEmpty(blogPostIds);
        testimonialIds = orEmpty(testimonialIds);
    }

    private static <T> List<T> orEmpty(List<T> values) {
        return values == null ? List.of() : List.copyOf(values);
    }

    private static <T> Set<T> orEmpty(Set<T> values) {
        return values == null ? Set.of() : Set.copyOf(values);
    }

    // These two image slots can be replaced in place. Publish only the approved bytes.
    public boolean matchesImage(String approvedDigest, byte[] content) {
        if (approvedDigest == null || content == null) return false;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(content);
            return HexFormat.of().formatHex(digest).equalsIgnoreCase(approvedDigest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
