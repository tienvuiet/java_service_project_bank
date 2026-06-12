package ra.demo.service;

import org.springframework.web.multipart.MultipartFile;
import ra.demo.model.dto.request.AccountOpeningRequest;
import ra.demo.model.dto.response.AccountOpeningResponse;

public interface AccountOpeningService {
    AccountOpeningResponse openAccount(AccountOpeningRequest request, MultipartFile idCardFrontFile);
}
