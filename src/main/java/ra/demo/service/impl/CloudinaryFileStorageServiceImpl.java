package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ra.demo.service.FileStorageService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "cloudinary")
public class CloudinaryFileStorageServiceImpl implements FileStorageService {
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );
    private static final Pattern SECURE_URL_PATTERN = Pattern.compile("\"secure_url\"\\s*:\\s*\"([^\"]+)\"");

    @Value("${app.cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${app.cloudinary.api-key:}")
    private String apiKey;

    @Value("${app.cloudinary.api-secret:}")
    private String apiSecret;

    @Value("${app.cloudinary.kyc-folder:rikkei_bank/kyc}")
    private String kycFolder;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public String storeKycImage(MultipartFile file, String username) {
        validateConfig();
        validateFile(file);

        try {
            long timestamp = Instant.now().getEpochSecond();
            String publicId = sanitize(username) + "-" + UUID.randomUUID();
            String signature = sha1("folder=" + kycFolder
                    + "&public_id=" + publicId
                    + "&timestamp=" + timestamp
                    + apiSecret);

            String boundary = "----RikkeiBankBoundary" + UUID.randomUUID();
            byte[] body = buildMultipartBody(boundary, file, timestamp, publicId, signature);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload"))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Cloudinary upload that bai: " + response.body());
            }

            return extractSecureUrl(response.body());
        } catch (IOException e) {
            throw new IllegalStateException("Khong the upload file eKYC len Cloudinary", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Upload file eKYC len Cloudinary bi gian doan", e);
        }
    }

    private byte[] buildMultipartBody(
            String boundary,
            MultipartFile file,
            long timestamp,
            String publicId,
            String signature
    ) throws IOException {
        String lineBreak = "\r\n";
        StringBuilder builder = new StringBuilder();
        appendTextPart(builder, boundary, "api_key", apiKey);
        appendTextPart(builder, boundary, "timestamp", String.valueOf(timestamp));
        appendTextPart(builder, boundary, "folder", kycFolder);
        appendTextPart(builder, boundary, "public_id", publicId);
        appendTextPart(builder, boundary, "signature", signature);
        builder.append("--").append(boundary).append(lineBreak)
                .append("Content-Disposition: form-data; name=\"file\"; filename=\"")
                .append(file.getOriginalFilename() != null ? file.getOriginalFilename() : publicId)
                .append("\"").append(lineBreak)
                .append("Content-Type: ").append(file.getContentType()).append(lineBreak)
                .append(lineBreak);

        byte[] header = builder.toString().getBytes(StandardCharsets.UTF_8);
        byte[] fileBytes = file.getBytes();
        byte[] footer = (lineBreak + "--" + boundary + "--" + lineBreak).getBytes(StandardCharsets.UTF_8);
        byte[] body = new byte[header.length + fileBytes.length + footer.length];
        System.arraycopy(header, 0, body, 0, header.length);
        System.arraycopy(fileBytes, 0, body, header.length, fileBytes.length);
        System.arraycopy(footer, 0, body, header.length + fileBytes.length, footer.length);
        return body;
    }

    private void appendTextPart(StringBuilder builder, String boundary, String name, String value) {
        builder.append("--").append(boundary).append("\r\n")
                .append("Content-Disposition: form-data; name=\"").append(name).append("\"").append("\r\n")
                .append("\r\n")
                .append(value)
                .append("\r\n");
    }

    private String extractSecureUrl(String responseBody) {
        Matcher matcher = SECURE_URL_PATTERN.matcher(responseBody);
        if (matcher.find()) {
            return matcher.group(1).replace("\\/", "/");
        }
        throw new IllegalStateException("Cloudinary khong tra ve secure_url");
    }

    private void validateConfig() {
        if (!StringUtils.hasText(cloudName) || !StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
            throw new IllegalStateException("Thieu cau hinh Cloudinary cloud-name/api-key/api-secret");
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

    private String sanitize(String value) {
        return value.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private String sha1(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte current : bytes) {
                hex.append(String.format("%02x", current));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Khong the tao chu ky Cloudinary", e);
        }
    }
}
