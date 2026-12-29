package com.fameel.portfolio.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;

final class PhotoFormat {

    private static final byte[] PNG_HEADER = { (byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10 };
    private static final byte[] JPEG_HEADER = { (byte) 0xff, (byte) 0xd8, (byte) 0xff };

    private PhotoFormat() {}

    static byte[] read(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image is empty");
        }
        return file.getBytes();
    }

    static String contentType(byte[] content) {
        if (startsWith(content, PNG_HEADER)) {
            return "image/png";
        }
        if (startsWith(content, JPEG_HEADER)) {
            return "image/jpeg";
        }
        throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Photo must be a JPEG or PNG");
    }

    private static boolean startsWith(byte[] content, byte[] header) {
        return content.length > header.length &&
                Arrays.equals(content, 0, header.length, header, 0, header.length);
    }
}
