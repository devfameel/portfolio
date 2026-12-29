package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.ProfileFileResponse;
import com.fameel.portfolio.dtos.ProfileRequest;
import com.fameel.portfolio.dtos.ProfileResponse;
import com.fameel.portfolio.entity.Profile;
import com.fameel.portfolio.entity.ProfileFile;
import com.fameel.portfolio.entity.ProfileFile.Kind;
import com.fameel.portfolio.entity.User;
import com.fameel.portfolio.repository.ProfileFileRepository;
import com.fameel.portfolio.repository.ProfileRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class ProfileService {

    private static final long MAX_FILE_BYTES = 5 * 1024 * 1024;
    private static final byte[] PDF_HEADER = { '%', 'P', 'D', 'F', '-' };

    private final ProfileRepository profiles;
    private final ProfileFileRepository files;
    private final UserRepository users;

    public ProfileService(ProfileRepository profiles, ProfileFileRepository files, UserRepository users) {
        this.profiles = profiles;
        this.files = files;
        this.users = users;
    }

    public ProfileResponse get(Long userId) {
        return toResponse(requireProfile(userId), userId);
    }

    @Transactional
    public ProfileResponse save(Long userId, ProfileRequest request) {
        User owner = users.lockById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Profile profile = profiles.findById(userId).orElseGet(() -> new Profile(owner));
        profile.update(request.firstName(), request.middleName(), request.lastName(),
                request.address(), request.title(), request.bio(), request.location());
        return toResponse(profiles.save(profile), userId);
    }

    @Transactional
    public void delete(Long userId) {
        users.lockById(userId);
        Profile profile = requireProfile(userId);
        files.deleteForProfile(userId);
        profiles.delete(profile);
    }

    @Transactional
    public ProfileFileResponse upload(Long userId, Kind kind, MultipartFile file) throws IOException {
        users.lockById(userId);
        Profile profile = requireProfile(userId);
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds 5 MB");
        }

        byte[] content = file.getBytes();
        String contentType = detectContentType(kind, content);
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File name is required");
        }

        // Keep only the base name and strip control characters before using it in response headers.
        fileName = fileName.replace('\\', '/');
        fileName = fileName.substring(fileName.lastIndexOf('/') + 1)
                .replaceAll("\\p{Cntrl}", "").strip();
        if (fileName.isEmpty() || fileName.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name");
        }

        ProfileFile saved = files.save(new ProfileFile(profile, kind, fileName, contentType, content));
        return new ProfileFileResponse(saved.getId(), saved.getFileName(), saved.getContentType(), saved.getSize());
    }

    public ProfileFile getFile(Long userId, Kind kind, Long fileId) {
        return files.findByProfile_IdAndKindAndId(userId, kind, fileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile file not found"));
    }

    @Transactional
    public void deleteFile(Long userId, Kind kind, Long fileId) {
        files.delete(getFile(userId, kind, fileId));
    }

    private Profile requireProfile(Long userId) {
        return profiles.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private ProfileResponse toResponse(Profile profile, Long userId) {
        return new ProfileResponse(profile.getFirstName(), profile.getMiddleName(), profile.getLastName(),
                profile.getAddress(), profile.getTitle(), profile.getBio(), profile.getLocation(),
                files.findByProfile_IdAndKindOrderById(userId, Kind.PHOTO),
                files.findByProfile_IdAndKindOrderById(userId, Kind.RESUME));
    }

    private String detectContentType(Kind kind, byte[] content) {
        if (kind == Kind.PHOTO) {
            return PhotoFormat.contentType(content);
        }
        if (startsWith(content, PDF_HEADER)) {
            return "application/pdf";
        }
        throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Resume must be a PDF");
    }

    private boolean startsWith(byte[] content, byte[] header) {
        return content.length > header.length &&
                Arrays.equals(content, 0, header.length, header, 0, header.length);
    }
}
