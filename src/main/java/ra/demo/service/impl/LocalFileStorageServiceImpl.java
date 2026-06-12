package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ra.demo.service.FileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
@RequiredArgsConstructor
public class LocalFileStorageServiceImpl implements FileStorageService {
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public String storeKycImage(MultipartFile file, String username) {
        validateFile(file);

        try {
            Path baseDir = Paths.get(uploadDir, "kyc").toAbsolutePath().normalize();
            Files.createDirectories(baseDir);

            String extension = extractExtension(file.getOriginalFilename(), file.getContentType());
            String filename = username + "-" + UUID.randomUUID() + extension;
            Path target = baseDir.resolve(filename);
            file.transferTo(target);

            return "/uploads/kyc/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Khong the luu file eKYC", e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File eKYC khong duoc de trong");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("File eKYC khong duoc vuot qua 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Chi chap nhan anh JPG, PNG, WEBP");
        }
    }

    private String extractExtension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        if ("image/png".equals(contentType)) {
            return ".png";
        }
        if ("image/webp".equals(contentType)) {
            return ".webp";
        }
        return ".jpg";
    }
}
