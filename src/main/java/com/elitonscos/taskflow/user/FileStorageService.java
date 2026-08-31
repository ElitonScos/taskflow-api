package com.elitonscos.taskflow.user;

import com.elitonscos.taskflow.exception.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final List<String> ALLOWED_TYPES = List.of("image/png", "image/jpeg", "image/webp");
    private static final long MAX_SIZE_BYTES = 2 * 1024 * 1024;

    private final Path uploadDirectory;
    private final String publicBaseUrl;

    public FileStorageService(
            @Value("${taskflow.uploads.directory}") String uploadDirectory,
            @Value("${taskflow.uploads.public-base-url}") String publicBaseUrl) {
        this.uploadDirectory = Path.of(uploadDirectory);
        this.publicBaseUrl = publicBaseUrl;
        try {
            Files.createDirectories(this.uploadDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create uploads directory", exception);
        }
    }

    public String storeAvatar(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File is empty");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PNG, JPEG or WEBP images are allowed");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File must be smaller than 2MB");
        }

        String extension = switch (file.getContentType()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String filename = UUID.randomUUID() + extension;

        try {
            Files.copy(file.getInputStream(), uploadDirectory.resolve(filename));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the file");
        }

        return publicBaseUrl + "/" + filename;
    }
}
