package in.brillianceschool.portal.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_NOTICE_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_GALLERY_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "pdf");

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:uploads/}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot.resolve("notices"));
            Files.createDirectories(this.uploadRoot.resolve("gallery"));
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize local upload directories", ex);
        }
    }

    public StoredFile storeNoticeAttachment(MultipartFile file) {
        return store(file, "notices", ALLOWED_NOTICE_EXTENSIONS);
    }

    public StoredFile storeGalleryImage(MultipartFile file) {
        return store(file, "gallery", ALLOWED_GALLERY_EXTENSIONS);
    }

    private StoredFile store(MultipartFile file, String folder, Set<String> allowedExtensions) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty.");
        }

        String rawName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
        String ext = getExtension(rawName);
        if (!allowedExtensions.contains(ext)) {
            throw new IllegalArgumentException("Unsupported file format '." + ext + "'. Allowed: " + allowedExtensions);
        }

        String storedFilename = UUID.randomUUID() + "." + ext;
        Path targetDir = this.uploadRoot.resolve(folder).normalize();
        Path targetPath = targetDir.resolve(storedFilename).normalize();

        if (!targetPath.startsWith(targetDir)) {
            throw new IllegalArgumentException("Invalid upload path.");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save uploaded file: " + rawName, ex);
        }

        String type = "pdf".equals(ext) ? "PDF" : "IMAGE";
        String publicUrl = "/uploads/" + folder + "/" + storedFilename;
        return new StoredFile(publicUrl, type, rawName);
    }

    public void deleteIfLocalUpload(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith("/uploads/")) {
            return;
        }
        String relative = publicUrl.substring("/uploads/".length());
        Path target = this.uploadRoot.resolve(relative).normalize();
        if (target.startsWith(this.uploadRoot)) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
            }
        }
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    public record StoredFile(String publicUrl, String attachmentType, String originalFilename) {}
}