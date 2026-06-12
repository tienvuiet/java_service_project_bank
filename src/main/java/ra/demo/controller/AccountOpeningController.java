package ra.demo.controller;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import ra.demo.model.dto.request.AccountOpeningRequest;
import ra.demo.model.dto.response.AccountOpeningResponse;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.service.AccountOpeningService;

import java.util.Iterator;

@RestController
@RequestMapping("/api/v1/account-opening")
@RequiredArgsConstructor
public class AccountOpeningController {
    private final AccountOpeningService accountOpeningService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiDataResponse<AccountOpeningResponse>> openAccount(
            @Valid @ModelAttribute AccountOpeningRequest request,
            HttpServletRequest servletRequest
    ) {
        MultipartFile idCardFrontFile = extractKycFile(servletRequest);
        AccountOpeningResponse response = accountOpeningService.openAccount(request, idCardFrontFile);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiDataResponse<>(
                        true,
                        "Dang ky mo tai khoan thanh cong",
                        response,
                        null,
                        HttpStatus.CREATED
                )
        );
    }

    private MultipartFile extractKycFile(HttpServletRequest request) {
        if (!(request instanceof MultipartHttpServletRequest multipartRequest)) {
            throw new IllegalArgumentException("Request phai la multipart/form-data");
        }

        MultipartFile file = multipartRequest.getFile("idCardFrontFile");
        if (file != null) {
            return file;
        }

        Iterator<String> fileNames = multipartRequest.getFileNames();
        if (fileNames.hasNext()) {
            return multipartRequest.getFile(fileNames.next());
        }

        throw new IllegalArgumentException("Vui long gui kem idCardFrontFile");
    }
}
