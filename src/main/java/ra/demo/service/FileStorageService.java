package ra.demo.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeKycImage(MultipartFile file, String username);
}
